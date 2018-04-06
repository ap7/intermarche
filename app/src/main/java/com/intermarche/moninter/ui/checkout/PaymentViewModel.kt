package com.intermarche.moninter.ui.checkout

import android.arch.lifecycle.ViewModel
import android.databinding.ObservableField
import android.support.annotation.VisibleForTesting
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.account.management.address.BillingUserAddressViewModel
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.toMaybe

class PaymentViewModelFactory(private val userProfile: UserProfile) {
    fun supply() = PaymentViewModel(userProfile)
}

class PaymentViewModel(private val userProfile: UserProfile) : ViewModel() {

    /* *********************************************
     * Exposed values
     * *********************************************/
    val billingAddress = ObservableField<BillingUserAddressViewModel>()

    var listener: Listener? = null

    /* *********************************************
     * Internal
     * *********************************************/
    private val compositeDisposable = CompositeDisposable()

    @VisibleForTesting fun subscribeToBillingAddressChanges() {
        compositeDisposable += userProfile.observeAccount()
                .flatMapMaybe { it.address.toMaybe() }
                .map { address -> BillingUserAddressViewModel(address, { listener?.onEditBillingAddress(address) }, R.string.payment_billing_address) }
                .subscribeOn(ItmSchedulers.computation())
                .subscribe(billingAddress::set)
    }

    /* *********************************************
     * Lifecycle
     * *********************************************/
    init {
        subscribeToBillingAddressChanges()
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    /* *********************************************
     * Listener
     * *********************************************/

    interface Listener {
        fun onEditBillingAddress(address: BillingAddress)
    }
}