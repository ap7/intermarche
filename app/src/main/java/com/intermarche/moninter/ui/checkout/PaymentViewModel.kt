package com.intermarche.moninter.ui.checkout

import android.arch.lifecycle.Lifecycle.Event
import android.arch.lifecycle.LifecycleObserver
import android.arch.lifecycle.OnLifecycleEvent
import android.arch.lifecycle.ViewModel
import android.databinding.Observable
import android.databinding.Observable.OnPropertyChangedCallback
import android.databinding.ObservableField
import android.support.annotation.VisibleForTesting
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.FormValidator
import com.intermarche.moninter.ui.account.management.address.BillingUserAddressViewModel
import com.intermarche.moninter.ui.utils.databinding.observe
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.toMaybe
import io.reactivex.subjects.BehaviorSubject

class PaymentViewModelFactory(private val userProfile: UserProfile, private val loyaltyRepository: LoyaltyRepository) {
    fun supply(checkoutViewModel: CheckoutViewModel) = PaymentViewModel(checkoutViewModel, userProfile, loyaltyRepository)
}

class PaymentViewModel(
        @Deprecated("Bridge parameter to avoid doing complete refactoring") private val checkoutViewModel: CheckoutViewModel,
        private val userProfile: UserProfile,
        loyaltyRepository: LoyaltyRepository,
        val formValidator: FormValidator = FormValidator()) : ViewModel(), LifecycleObserver {

    /* *********************************************
     * Exposed values
     * *********************************************/
    val billingAddress = ObservableField<BillingUserAddressViewModel>()

    val cashback = CashbackViewModel(userProfile, loyaltyRepository)

    val paymentDetails = ObservableField<PaymentDetailsViewModel>()

    var listener: Listener? = null

    fun validate(): Boolean = formValidator.validateForm() && cashback.isValid() && paymentDetails.get().isValid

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
    fun subscribeToReductionChanges() {
        compositeDisposable += cashback.validatedAmount.subscribe {
            refreshPaymentSummary()
            checkoutViewModel.cashbackAmount = it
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
        subscribeToReductionChanges()
        subscribeToCashbackActivationChanges()
    }

    @OnLifecycleEvent(Event.ON_RESUME)
    fun refreshPaymentSummary() {
        paymentDetails.set(PaymentDetailsViewModel(checkoutViewModel.cartPrice, checkoutViewModel.fees, cashback.validatedAmount.value))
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
    }
}