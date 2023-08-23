package com.intermarche.moninter.ui.account.management.address

import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.address.BillingAddress
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.domain.account.address.UserAddressesRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.mapState
import com.intermarche.moninter.ui.shared.viewmodel.ActionListHeaderViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ListHeaderViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class AccountAddressesViewModelFactory(
    private val addressesRepository: UserAddressesRepository,
    private val onlinePreferences: OnlinePreferences,
) {
    fun supply() = AccountAddressesViewModel(addressesRepository, onlinePreferences)
}

/**
 * Show user addresses (billing and shipping)
 */
class AccountAddressesViewModel(
    private val addressesRepository: UserAddressesRepository,
    private val onlinePreferences: OnlinePreferences,
) : ViewModel(), DefaultLifecycleObserver {

    /* *********************************************
     * Exposed
     * *********************************************/

    val addressItems = ObservableArrayList<AutobindedViewModel>()
    val isLoading = ObservableBoolean(false)
    var hasNoAddress = ObservableBoolean(false)
    var hasNoDeliveryAddress = false

    fun refresh() = fetchData()

    /* *********************************************
     * Presentation Business
     * *********************************************/
    private val compositeDisposable = CompositeDisposable()

    private fun onState(state: State<List<UserAddress>>) {
        isLoading.set(state.loading)
        if (state.loading) return // Do not erase screen when data is loading

        addressItems.clear()

        // Billing address
        addressItems.add(ListHeaderViewModel(R.string.account_addresses_billing_address))
        val billingAddress = onlinePreferences.getAccount()?.address
        billingAddress?.let {
            addressItems.add(BillingUserAddressViewModel(it, ::onEditBillingAddress))
        }

        // Shipping addresses or empty
        addressItems.add(
            ActionListHeaderViewModel(
                string.account_addresses_delivery_addresses,
                R.drawable.ic_add,
                ::onNewShippingAddress,
            ),
        )
        addressItems.addAll(
            when {
                state.success -> {
                    if (billingAddress == null && state.asSuccess().data.isEmpty()) {
                        hasNoAddress.set(true)
                    } else {
                        hasNoAddress.set(false)
                    }
                    state.asSuccess().data.toSuccessViewModels()
                }
                state.error -> {
                    if (billingAddress == null && state.asSuccess().data.isEmpty()) {
                        hasNoAddress.set(true)
                    } else {
                        hasNoAddress.set(false)
                    }
                    state.asError().throwable.toErrorViewModels()
                }
                else -> throw IllegalStateException("Unexpected state $state")
            },
        )
    }

    private fun Throwable.toErrorViewModels(): List<AutobindedViewModel> =
        listOf(
            EmptyStateViewModel(
                titleRes = toCommonErrorStringRes(),
                imageRes = drawable.img_warning_connect,
                actions = listOf(
                    ActionViewModel(
                        actionRes = R.string.retry,
                        onClick = { fetchData() },
                        isPrimary = false,
                    ),
                ),
            ),
        )

    private fun List<UserAddress>.toSuccessViewModels(): List<AutobindedViewModel> =
        if (isEmpty()) {
            hasNoDeliveryAddress = true
            listOf(
                EmptyStateViewModel(
                    titleRes = string.account_addresses_no_delivery_address_title,
                    imageRes = drawable.img_shipping,
                    infoRes = string.account_addresses_no_delivery_address_desc,
                ),
            )
        } else {
            hasNoDeliveryAddress = false
            map { ShippingUserAddressViewModel(it, ::onEditShippingAddress) }
        }

    /* ****************************************
     * Listeners
     * ****************************************/

    private fun onEditBillingAddress(userAddress: BillingAddress) {
        listener?.onEditBillingAddress(userAddress)
    }

    private fun onEditShippingAddress(userAddress: UserAddress) {
        listener?.onEditShippingAddress(userAddress)
    }

    fun onCompleateProfil() {
        listener?.oncompleteProfile()
    }

    private fun onNewShippingAddress() {
        listener?.onNewShippingAddress()
    }

    /* *********************************************
     * Lifecycle
     * *********************************************/
    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        fetchData()
    }

    internal fun fetchData() {
        compositeDisposable.clear()
        compositeDisposable += addressesRepository.getUserAddresses()
            .toObservable()
            .subscribeOn(ItmSchedulers.io())
            .map { it.shippingAddresses }
            .mapState()
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                onState(it)
            }, {
                Timber.e(it.toString())
            })
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    /* *********************************************
     * Listener
     * *********************************************/
    var listener: Listener? = null

    interface Listener {
        fun onEditBillingAddress(billingAddress: BillingAddress)
        fun onEditShippingAddress(userAddress: UserAddress)
        fun onNewShippingAddress()
        fun oncompleteProfile()
    }
}
