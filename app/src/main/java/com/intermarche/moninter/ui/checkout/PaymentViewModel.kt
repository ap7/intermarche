package com.intermarche.moninter.ui.checkout

import android.arch.lifecycle.Lifecycle.Event
import android.arch.lifecycle.LifecycleObserver
import android.arch.lifecycle.OnLifecycleEvent
import android.arch.lifecycle.ViewModel
import android.databinding.ObservableField
import android.support.annotation.VisibleForTesting
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.discount.DiscountCodeRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.account.management.address.BillingUserAddressViewModel
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.utils.databinding.observe
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.toMaybe

class PaymentViewModelFactory(private val userProfile: UserProfile,
                              private val loyaltyRepository: LoyaltyRepository,
                              private val discountCodeRepository: DiscountCodeRepository,
                              private val resources: AndroidResources) {
    fun supply(checkoutViewModel: CheckoutViewModel) = PaymentViewModel(checkoutViewModel, userProfile, loyaltyRepository, discountCodeRepository, resources)
}

class PaymentViewModel(
        @Deprecated("Bridge parameter to avoid doing complete refactoring") private val checkoutViewModel: CheckoutViewModel,
        private val userProfile: UserProfile,
        loyaltyRepository: LoyaltyRepository,
        discountRepository: DiscountCodeRepository,
        resources: AndroidResources,
        val formValidator: FormValidator = FormValidator()) : ViewModel(), LifecycleObserver {

    /* *********************************************
     * Exposed values
     * *********************************************/
    val billingAddress = ObservableField<BillingUserAddressViewModel>()

    val cashback = CashbackViewModel(userProfile, loyaltyRepository)

    val discount = DiscountViewModel(userProfile = userProfile,
                                     discountCodeRepository = discountRepository,
                                     currentBenefitCode = checkoutViewModel.currentBenefitCode,
                                     deliveryType = checkoutViewModel.form.pickedDeliveryMethod?.deliveryType,
                                     resources = resources)

    val paymentDetails = ObservableField<PaymentDetailsViewModel>()

    var listener: Listener? = null

    //TODO : Check if we have proper feedback to user on why validation failed for the cases cashback.isValid() == false and paymentDetails.get().isValid == false
    fun validate(): Boolean = formValidator.validateForm() && cashback.isValid() && paymentDetails.get().isValid

    fun showTermsOfSale() {
        val storeId = userProfile.getAccount()?.storeId ?: return
        listener?.onRequestTermsOfSale("${BuildConfig.TOS_BASE_URL}/$storeId")
    }

    /* *********************************************
     * Internal
     * *********************************************/
    private val compositeDisposable = CompositeDisposable()

    @VisibleForTesting
    fun subscribeToBillingAddressChanges() {
        compositeDisposable += userProfile.observeAccount()
                .flatMapMaybe { it.address.toMaybe() }
                .map { address -> BillingUserAddressViewModel(address, { listener?.onEditBillingAddress(address) }, R.string.payment_billing_address) }
                .subscribeOn(ItmSchedulers.computation())
                .subscribe(billingAddress::set)
    }

    @VisibleForTesting
    fun subscribeToCashbackChanges() {
        compositeDisposable += cashback.validatedAmount.subscribe {
            refreshPaymentSummary()
            checkoutViewModel.cashbackAmount = it
        }
    }

    //TODO: test
    @VisibleForTesting
    fun subscribeToDiscountAmountChanges() {
        compositeDisposable += discount.benefitCode
                .subscribe {
                    checkoutViewModel.currentBenefitCode = it.value
                    refreshPaymentSummary()
                }
    }

    @VisibleForTesting
    fun subscribeToCashbackActivationChanges() {
        compositeDisposable += cashback.isCashbackActive.observe().subscribe { listener?.onCashbackActivation(it) }
    }

    /* *********************************************
     * Lifecycle
     * *********************************************/
    init {
        subscribeToBillingAddressChanges()
        subscribeToCashbackChanges()
        subscribeToCashbackActivationChanges()
        subscribeToDiscountAmountChanges()
    }

    @OnLifecycleEvent(Event.ON_RESUME)
    fun refreshPaymentSummary() {
        cashback.maxPrefilledValue = checkoutViewModel.totalPayable - 1
        paymentDetails.set(PaymentDetailsViewModel(checkoutViewModel.cartPrice, checkoutViewModel.fees,
                                                   cashback.validatedAmount.value,
                                                   discount.validatedAmount.value))
    }


    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
        cashback.onCleared()
    }

    /* *********************************************
     * Listener
     * *********************************************/

    interface Listener {
        fun onEditBillingAddress(address: BillingAddress)
        fun onCashbackActivation(isActive: Boolean)
        fun onRequestTermsOfSale(url: String)
    }
}