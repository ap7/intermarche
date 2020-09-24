package com.intermarche.moninter.ui.checkout.payment

import androidx.annotation.VisibleForTesting
import androidx.databinding.ObservableField
import androidx.lifecycle.Lifecycle.Event
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.coupon.ComputeAvailableCouponsAmountInteractor
import com.intermarche.moninter.domain.discount.DiscountCodeRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.account.management.address.BillingUserAddressViewModel
import com.intermarche.moninter.ui.checkout.CashbackViewModel
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.checkout.DiscountViewModel
import com.intermarche.moninter.ui.checkout.TermsOfServiceViewModel
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.toMaybe
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber

class PaymentViewModelFactory(private val userProfile: UserProfile,
                              private val loyaltyRepository: LoyaltyRepository,
                              private val discountCodeRepository: DiscountCodeRepository,
                              private val couponInteractor: ComputeAvailableCouponsAmountInteractor,
                              private val resources: AndroidResources) {
    fun supply(checkoutViewModel: CheckoutViewModel) = PaymentViewModel(checkoutViewModel, userProfile, loyaltyRepository, discountCodeRepository, couponInteractor, resources)
}

class PaymentViewModel(
        @Deprecated("Bridge parameter to avoid doing complete refactoring") private var checkoutViewModel: CheckoutViewModel,
        private val userProfile: UserProfile,
        val loyaltyRepository: LoyaltyRepository,
        discountRepository: DiscountCodeRepository,
        couponInteractor: ComputeAvailableCouponsAmountInteractor,
        resources: AndroidResources,
        val formValidator: FormValidator = FormValidator()) : ViewModel(), LifecycleObserver {

    /* *********************************************
     * Exposed values
     * *********************************************/
    val billingAddress = ObservableField<BillingUserAddressViewModel>()

    val totalCartAmount: BehaviorSubject<Double> = BehaviorSubject.createDefault(checkoutViewModel.cartAmount)

    var cashback = CashbackViewModel(userProfile, loyaltyRepository, totalCartAmount)

    val discount = DiscountViewModel(userProfile = userProfile,
                                     discountCodeRepository = discountRepository,
                                     currentBenefitCode = checkoutViewModel.currentBenefitCode,
                                     deliveryType = checkoutViewModel.form.pickedDeliveryMethod?.deliveryType,
                                     cartAmount = checkoutViewModel.cartAmount,
                                     resources = resources,
                                     finalTotalCartAmount = totalCartAmount)

    var listener: Listener? = null
        set(value) {
            termsOfService.listener = value
            field = value
        }

    val termsOfService = TermsOfServiceViewModel(userProfile, listener, resources)

    val paymentDetails = ObservableField<PaymentDetailsViewModel>()

    val coupons = PaymentCouponViewModel(couponInteractor, resources, checkoutViewModel.form.pickedDeliveryMethod!!.accessMode, finalTotalCartAmount = totalCartAmount)


    //TODO : Check if we have proper feedback to user on why validation failed for the cases cashback.isValid() == false and paymentDetails.get().isValid == false
    fun validate(): Boolean {
        val testValidate = termsOfService.validateTos()
                && formValidator.validateForm()
                && cashback.isValid()
                && paymentDetails.get()!!.isValid
        if (testValidate) {
            paymentDetails.get()?.let {
                checkoutViewModel.paymentDetailsViewModel = it
                checkoutViewModel.totalOrderPaid = it.totalPriceWithoutLoyalty
            }
        }
        return testValidate
    }

    fun resetCashback() {
        cashback.reset()
    }


    /* *********************************************
     * Internal
     * *********************************************/
    private val compositeDisposable = CompositeDisposable()

    @VisibleForTesting
    fun subscribeToBillingAddressChanges() {
        compositeDisposable += userProfile.observeAccount()
                .filter { it.isPresent }
                .map { it.get() }
                .flatMapMaybe { it.address.toMaybe() }
                .map { address -> BillingUserAddressViewModel(address, { listener?.onEditBillingAddress(address) }, R.string.payment_billing_address) }
                .subscribeOn(ItmSchedulers.computation())
                .subscribe({ billingAddress.set(it) }, {
                    Timber.e(it)
                })
    }

    @VisibleForTesting
    fun subscribeToCashbackChanges() {
        compositeDisposable += cashback.validatedAmount.subscribe({
                                                                      refreshPaymentDetails()
                                                                      checkoutViewModel.cashbackAmount = it
                                                                  }, {
                                                                      Timber.e(it)
                                                                      CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.cashback.validatedAmount()")
                                                                  })
    }

    //TODO: test
    @VisibleForTesting
    fun subscribeToDiscountAmountChanges() {
        compositeDisposable += discount.benefitCode
                .subscribe({
                               checkoutViewModel.currentBenefitCode = it.value
                               refreshPaymentDetails()
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.discount.benefitCode()")
                           })
    }

    private fun subscribeToCouponChanges() {
        compositeDisposable += coupons.validatedAmount.subscribe({
                                                                     checkoutViewModel.form.useCoupons = it > 0.0
                                                                     refreshPaymentDetails()
                                                                 }, {
                                                                     Timber.e(it)
                                                                     CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.coupons.validatedAmount()")
                                                                 })
    }


    /* *********************************************
     * Lifecycle
     * *********************************************/
    init {
        subscribeToBillingAddressChanges()
        subscribeToCashbackChanges()
        subscribeToDiscountAmountChanges()
        subscribeToCouponChanges()
    }

    @OnLifecycleEvent(Event.ON_RESUME)
    fun refreshPaymentSummary() {
        val maxMinus1 = checkoutViewModel.totalPayable - 1
        coupons.maxValue = maxMinus1
        coupons.allCoupons = checkoutViewModel.userCoupons
        refreshPaymentDetails()
    }

    private fun refreshPaymentDetails() {
        paymentDetails.set(PaymentDetailsViewModel(checkoutViewModel.cartAmount, checkoutViewModel.fees,
                                                   cashback.validatedAmount.value,
                                                   discount.validatedAmount.value,
                                                   coupons.validatedAmount.value))
        paymentDetails.get()?.totalPrice?.let {
            totalCartAmount.onNext(it)
        }
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
        cashback.onCleared()
        coupons.onCleared()
    }

    /* *********************************************
     * Listener
     * *********************************************/

    interface Listener {
        fun onEditBillingAddress(address: BillingAddress)
        fun onRequestTermsOfSale(url: String)
    }
}
