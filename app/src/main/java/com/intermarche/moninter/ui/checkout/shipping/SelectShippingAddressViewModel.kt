package com.intermarche.moninter.ui.checkout.shipping

import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.domain.account.CandidateUserAddress
import com.intermarche.moninter.domain.account.UpsertShippingAddressInteractor
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber


class SelectShippingAddressViewModelFactory(private val userAddressesRepository: UserAddressesRepository, private val upsertShippingAddressInteractor: UpsertShippingAddressInteractor) {
    fun supply() = SelectShippingAddressViewModel(userAddressesRepository, upsertShippingAddressInteractor)
}

/**
 * ViewModel that lists shipping addresses for the current [com.intermarche.moninter.domain.store.Store].
 */
class SelectShippingAddressViewModel(private val userAddressesRepository: UserAddressesRepository, private val upsertShippingAddressInteractor: UpsertShippingAddressInteractor) : ViewModel() {

    /* *********************************************
     * Exposed
     * *********************************************/

    val addresses = ObservableArrayList<SelectableShippingAddressViewModel>()
    var isRestrictedToCurrentStore = true
    val isLoading = ObservableBoolean(false)
    val error = ObservableField<Int>()

    val compositeDisposable = CompositeDisposable()

    var selectedAddress: UserAddress? = null
        set(value) {
            field = value
            syncSelectedAddress()
        }
    var onAddressSelected = MutableLiveData<Boolean?>()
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
        compositeDisposable += userAddressesRepository.getShippableAddressesForCurrentStore()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnEvent { _, _ -> isLoading.set(false) }
                .subscribe(
                        { setAddresses(it) },
                        { throwable ->
                            Timber.e(throwable)
                            error.set(throwable.toCommonErrorStringRes())
                        })
    }

    private fun setAddresses(userAddresses: List<CandidateUserAddress>) {
        addresses.clear()
        addresses.addAll(userAddresses.map {
            SelectableShippingAddressViewModel(
                    rawAddress = it.userAddress,
                    isAvailable = it.isDelivered || !isRestrictedToCurrentStore,
                    onSelect = ::onSelect
            )
        })
        syncSelectedAddress()
    }

    private fun onSelect(userAddress: UserAddress) {
        if (selectedAddress?.id == userAddress.id) return
        compositeDisposable += upsertShippingAddressInteractor
                .execute(userAddress.id, userAddress.label, true, userAddress.addressInfo)
                .subscribeOn(ItmSchedulers.io())
                .doOnSubscribe { isLoading.set(true) }
                .onErrorComplete {
                    Timber.e(it)
                    true
                }
                .doFinally { isLoading.set(false) }
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               selectedAddress = userAddress.copy(isMainAddress = true)
                               onAddressSelected.value = true
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.upsertShippingAddressInteractor.execute()")
                           })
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