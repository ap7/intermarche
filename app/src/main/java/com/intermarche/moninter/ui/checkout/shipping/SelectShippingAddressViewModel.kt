package com.intermarche.moninter.ui.checkout.shipping

import android.arch.lifecycle.ViewModel
import android.databinding.ObservableArrayList
import android.databinding.ObservableBoolean
import android.databinding.ObservableField
import com.intermarche.moninter.R
import com.intermarche.moninter.data.network.NetworkUnavailableException
import com.intermarche.moninter.data.network.ServiceNotFoundException
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddresses
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber


class SelectShippingAddressViewModelFactory(private val userAddressesRepository: UserAddressesRepository) {
    fun supply() = SelectShippingAddressViewModel(userAddressesRepository)
}

/**
 * ViewModel that lists shipping addresses for the current [com.intermarche.moninter.domain.store.Store].
 */
class SelectShippingAddressViewModel(private val userAddressesRepository: UserAddressesRepository) : ViewModel() {

    /* *********************************************
     * Exposed
     * *********************************************/

    val addresses = ObservableArrayList<SelectableShippingAddressViewModel>()
    val isLoading = ObservableBoolean(false)
    val error = ObservableField<Int>()

    val compositeDisposable = CompositeDisposable()

    var selectedAddress: UserAddress? = null
        set(value) {
            field = value
            syncSelectedAddress()
        }

    /**
     * Retry fetching addresses.
     */
    fun retry() = fetchUserAddresses()

    /* *********************************************
     * Internal stuff
     * *********************************************/

    init {
        fetchUserAddresses()
    }

    internal fun fetchUserAddresses() {
        isLoading.set(true)
        error.set(null)
        compositeDisposable += userAddressesRepository.getUserAddresses()
                .subscribeOn(ItmSchedulers.io())
                .doOnEvent { _, _ -> isLoading.set(false) }
                .subscribe(
                        { setAddresses(it) },
                        { throwable ->
                            Timber.e(throwable)
                            error.set(when (throwable) {
                                          is NetworkUnavailableException, is ServiceNotFoundException -> R.string.error_no_network
                                          else -> R.string.error_unexpected
                                      })
                        })
    }

    private fun setAddresses(userAddresses: UserAddresses) {
        addresses.clear()
        addresses.addAll(userAddresses.shippingAddresses.map { SelectableShippingAddressViewModel(it, ::onSelect) })
        syncSelectedAddress()
    }

    private fun onSelect(userAddress: UserAddress) {
        selectedAddress = userAddress
    }

    private fun syncSelectedAddress() {
        addresses.forEach { viewModel ->
            viewModel.isSelected.set(viewModel.address.rawAddress.id == selectedAddress?.id)
        }
    }

    /* *********************************************
     * Lifecycle
     * *********************************************/

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

}