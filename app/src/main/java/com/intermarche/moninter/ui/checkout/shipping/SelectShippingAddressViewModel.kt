package com.intermarche.moninter.ui.checkout.shipping

import android.content.Context
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.address.UpsertShippingAddressInteractor
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.domain.checkout.CheckoutAddressesUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.checkout.shipping.SelectShippingAddressRedirection.AddressSelected
import com.intermarche.moninter.ui.checkout.shipping.SelectShippingAddressRedirection.CreateAddress
import com.intermarche.moninter.ui.checkout.shipping.SelectShippingAddressRedirection.EditAddress
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

class SelectShippingAddressViewModelFactory(
    private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
    private val upsertShippingAddressInteractor: UpsertShippingAddressInteractor
) : Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SelectShippingAddressViewModel(
            checkoutAddressesUseCase,
            upsertShippingAddressInteractor
        ) as T
    }
}

/**
 * ViewModel that lists shipping addresses for the current [com.intermarche.moninter.domain.store.Store].
 */
class SelectShippingAddressViewModel(
    private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
    private val upsertShippingAddressInteractor: UpsertShippingAddressInteractor,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO

) : ViewModel() {

    /* *********************************************
     * Exposed
     * *********************************************/

    val actionGoTo = LiveEvent<SelectShippingAddressRedirection>()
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

    /**
     * Retry fetching addresses.
     */
    fun retry() = fetchUserAddresses()

    fun getItemDecoration(context: Context): List<ItemDecoration> {
        return listOf(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
    }

    /* *********************************************
     * Internal stuff
     * *********************************************/

    init {
        fetchUserAddresses()
    }

    internal fun fetchUserAddresses() = viewModelScope.launch {
        isLoading.set(true)
        error.set(null)
        val res = withContext(backgroundDispatcher) {
            checkoutAddressesUseCase.getOtherShippingAddress()
        }

        res.onFailure { throwable ->
            Timber.e(throwable)
            isLoading.set(false)
            error.set(throwable.toCommonErrorStringRes())
        }.onSuccess {
            isLoading.set(false)
            setAddresses(it.shippingAddressesToDeliverable)
        }
    }

    private fun setAddresses(userAddresses: List<Pair<UserAddress, Boolean>>) {
        addresses.clear()
        addresses.addAll(
            userAddresses.map { (userAddress, isDelivered) ->
                SelectableShippingAddressViewModel(
                    rawAddress = userAddress,
                    isAvailable = isDelivered || !isRestrictedToCurrentStore,
                    parentViewModel = this
                )
            }
        )
        syncSelectedAddress()
    }

    fun onSelect(userAddress: UserAddress) {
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
                actionGoTo.pushEvent(AddressSelected)
            }, {
                Timber.e(it)
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.upsertShippingAddressInteractor.execute()"
                )
            })
    }

    fun onEdit(userAddress: UserAddress) {
        actionGoTo.pushEvent(EditAddress(userAddress, isRestrictedToCurrentStore))
    }

    fun onOptionsItemSelected(itemId: Int): Boolean {
        return when (itemId) {
            R.id.create_address -> {
                actionGoTo.pushEvent(CreateAddress(isRestrictedToCurrentStore))
                true
            }
            else -> false
        }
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

sealed class SelectShippingAddressRedirection {
    class EditAddress(
        val address: UserAddress,
        val isRestrictedToCurrentStore: Boolean
    ) : SelectShippingAddressRedirection()

    class CreateAddress(val isRestrictedToCurrentStore: Boolean) :
        SelectShippingAddressRedirection()

    object AddressSelected : SelectShippingAddressRedirection()
}
