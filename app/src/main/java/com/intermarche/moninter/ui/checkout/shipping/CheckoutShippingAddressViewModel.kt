package com.intermarche.moninter.ui.checkout.shipping

import android.arch.lifecycle.ViewModel
import android.databinding.ObservableBoolean
import android.databinding.ObservableField
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber

class DeliveryShippingViewModelFactory(private val userAddressesRepository: UserAddressesRepository) {
    fun supply() = CheckoutShippingAddressViewModel(userAddressesRepository)
}

/**
 * View Model of the shipping step inside the checkout workflow.
 */
class CheckoutShippingAddressViewModel(private val userAddressesRepository: UserAddressesRepository) : ViewModel() {

    private val compositeDisposable = CompositeDisposable()

    /* *********************************************
     * Exposed
     * *********************************************/
    val deliveryAddress = ObservableField<UserAddressViewModel>()
    val isLoading = ObservableBoolean(false)

    /**
     * Force address (manual user operation)
     */
    fun updateAddress(address: UserAddress) {
        deliveryAddressSubject.onNext(address)
    }

    /**
     * Retrocomp observer to connect with huge checkout ViewModel
     */
    fun observeAddress(): Observable<UserAddress> = deliveryAddressSubject

    /**
     * When user presses button to change address
     */
    fun onEditShippingAddress() = listener?.onEditDeliveryAddress(deliveryAddressSubject.value)

    /* *********************************************
     * Internal
     * *********************************************/
    private val deliveryAddressSubject = BehaviorSubject.create<UserAddress>()

    init {
        compositeDisposable += deliveryAddressSubject.subscribe {address ->
            deliveryAddress.set(UserAddressViewModel(address))
        }
        fetchDefaultAddress()
    }

    /* *********************************************
     * Other
     * *********************************************/

    /**
     * Force fetch default address. This is done at viewModel init time, but for some reason this could be re-processed
     * if necessary (network error, etc...)
     */
    fun fetchDefaultAddress() {
        isLoading.set(true)
        compositeDisposable += userAddressesRepository.getFirstShippingAddressForUserStore()
                .subscribeOn(ItmSchedulers.io())
                .doOnEvent { _, _ -> isLoading.set(false) }
                .subscribe(
                        this::setDefaultAddress,
                        { Timber.e(it, "Failed to load a shipping address") }
                )
    }

    private fun setDefaultAddress(defaultAddress: UserAddress) {
        if (!deliveryAddressSubject.hasValue()) {
            deliveryAddressSubject.onNext(defaultAddress)
        }
    }


    /* *********************************************
     * Lifecycle
     * *********************************************/

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    /* *********************************************
     * Callbacks
     * *********************************************/

    /**
     * ViewModel Callbacks
     */
    var listener: Listener? = null


    interface Listener {
        /**
         * Invoked when user presses the address cell for edition.
         */
        fun onEditDeliveryAddress(currentAddress: UserAddress?)
    }

}