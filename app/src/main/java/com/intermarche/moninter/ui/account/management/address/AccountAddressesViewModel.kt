package com.intermarche.moninter.ui.account.management.address

import android.arch.lifecycle.ViewModel
import android.databinding.ObservableArrayList
import android.databinding.ObservableBoolean
import android.support.annotation.VisibleForTesting
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.checkout.shipping.UserAddressViewModel
import com.intermarche.moninter.ui.mapState
import com.intermarche.moninter.ui.shared.viewmodel.ActionListHeaderViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ListHeaderViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable

class AccountAddressesViewModelFactory(private val addressesRepository: UserAddressesRepository, private val onlinePreferences: OnlinePreferences) {
    fun supply() = AccountAddressesViewModel(addressesRepository, onlinePreferences)
}

/**
 * Show user addresses (billing and shipping)
 */
class AccountAddressesViewModel(private val addressesRepository: UserAddressesRepository, private val onlinePreferences: OnlinePreferences) : ViewModel() {

    /* *********************************************
     * Exposed
     * *********************************************/

    val addressItems = ObservableArrayList<AutobindedViewModel>()
    val isLoading = ObservableBoolean(false)

    /* *********************************************
     * Presentation Business
     * *********************************************/
    private val compositeDisposable = CompositeDisposable()

    internal fun fetchData() {
        compositeDisposable += addressesRepository.getUserAddresses()
                .toObservable()
                .subscribeOn(ItmSchedulers.io())
                .map { it.shippingAddresses }
                .mapState()
                .subscribe(::onState)
    }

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
        addressItems.add(ActionListHeaderViewModel(string.account_addresses_delivery_addresses, R.drawable.ic_add, ::onNewShippingAddress))
        addressItems.addAll(
                when {
                    state.success -> state.asSuccess().data.toSuccessViewModels()
                    state.error -> state.asError().throwable.toErrorViewModels()
                    else -> throw IllegalStateException("Unexpected state $state")
                }
        )
    }

    private fun Throwable.toErrorViewModels(): List<AutobindedViewModel> =
            listOf(EmptyStateViewModel(
                    titleRes = toCommonErrorStringRes(),
                    imageRes = drawable.img_retry,
                    actions = listOf(
                            ActionViewModel(actionRes = R.string.retry, onClick = { fetchData() }, isPrimary = false)
                    )
            ))

    private fun List<UserAddress>.toSuccessViewModels(): List<AutobindedViewModel> =
            if (isEmpty()) {
                listOf(EmptyStateViewModel(
                        titleRes = string.account_addresses_no_delivery_address_title,
                        imageRes = drawable.img_address,
                        infoRes = string.account_addresses_no_delivery_address_desc
                ))
            } else {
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

    private fun onNewShippingAddress() {
        listener?.onNewShippingAddress()
    }

    /* *********************************************
     * Lifecycle
     * *********************************************/
    init {
        fetchData()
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
        fun onGotoCompleteAccount()
        fun onEditBillingAddress(billingAddress: BillingAddress)
        fun onEditShippingAddress(userAddress: UserAddress)
        fun onNewShippingAddress()
    }
}

class BillingUserAddressViewModel(@VisibleForTesting val rawAddress: BillingAddress, private val onEditAddress: (BillingAddress) -> Unit,
                                  override val layout: Int = R.layout.account_address_billing, override val variable: Int = BR.model) : AutobindedViewModel {
    val address = rawAddress.address
    val city = rawAddress.city
    val country = rawAddress.country.label

    fun onEditAddress() = onEditAddress(rawAddress)
}

class ShippingUserAddressViewModel(private val rawAddress: UserAddress, private val onEditAddress: (UserAddress) -> Unit,
                                   override val layout: Int = R.layout.account_address_shipping, override val variable: Int = BR.model) : AutobindedViewModel {
    val address: UserAddressViewModel = UserAddressViewModel(rawAddress)

    fun onEditAddress() = onEditAddress(rawAddress)
}