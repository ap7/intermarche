package com.intermarche.moninter.ui.account.management.address

import android.arch.lifecycle.ViewModel
import android.databinding.ObservableArrayList
import android.databinding.ObservableBoolean
import android.databinding.ObservableField
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.R.string
import com.intermarche.moninter.data.network.account.management.asUserAddress
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddresses
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.checkout.shipping.UserAddressViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ListHeaderViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber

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
    val emptyState = ObservableField<EmptyStateViewModel>()

    /* *********************************************
     * Presentation Business
     * *********************************************/
    private val compositeDisposable = CompositeDisposable()

    internal fun fetchData() {
        isLoading.set(true)
        emptyState.set(null)

        compositeDisposable += addressesRepository.getUserAddresses()
                .map { it.toCompleteResult() }
                .onErrorResumeNext { throwable ->
                    onlinePreferences.getAccount()?.asUserAddress()?.let {
                        Single.just(it.toPartialResult(throwable))
                    } ?: Single.error(throwable)
                }
                .subscribeOn(ItmSchedulers.io())
                .doFinally { isLoading.set(false) }
                .subscribe(
                        ::setUserAddresses,
                        ::setError
                )
    }

    private fun setError(throwable: Throwable) {
        Timber.e(throwable, "Error while fetching user addresses")

        emptyState.set(EmptyStateViewModel(
                titleRes = throwable.toCommonErrorStringRes(),
                imageRes = drawable.img_retry,
                actions = listOf(
                        ActionViewModel(actionRes = R.string.retry, onClick = { fetchData() }, isPrimary = false)
                )
        ))
    }

    private fun setUserAddresses(result: UserAddressResult) {
        addressItems.clear()

        // Billing
        val userAddresses = result.first
        addressItems.add(ListHeaderViewModel(R.string.account_addresses_billing_address))
        addressItems.addAll(userAddresses.billingAddresses.map { BillingUserAddressViewModel(it, ::onEditBillingAddress) })

        // Shipping
        addressItems.add(ListHeaderViewModel(R.string.account_addresses_delivery_addresses))
        val throwable = result.second
        when {
            throwable != null -> addressItems.add(EmptyStateViewModel(
                    titleRes = throwable.toCommonErrorStringRes(),
                    imageRes = drawable.img_retry,
                    actions = listOf(
                            ActionViewModel(actionRes = R.string.retry, onClick = { fetchData() }, isPrimary = false)
                    )
            ))
            userAddresses.shippingAddresses.isEmpty() -> addressItems.add(EmptyStateViewModel(
                    titleRes = string.account_addresses_no_delivery_address_title,
                    imageRes = drawable.img_address,
                    infoRes = string.account_addresses_no_delivery_address_desc
            ))
            else -> addressItems.addAll(userAddresses.shippingAddresses.map { ShippingUserAddressViewModel(it, ::onEditShippingAddress) })
        }
        emptyState.set(
                if (userAddresses.isEmpty()) {
                    EmptyStateViewModel(titleRes = R.string.account_empty_address_title,
                                        imageRes = R.drawable.img_add_address,
                                        infoRes = R.string.account_empty_address_desc,
                                        actions = listOf(
                                                ActionViewModel(actionRes = R.string.account_empty_address_button,
                                                                onClick = ::onClickCompleteAccount)
                                        )
                    )
                } else {
                    null
                }
        )
    }

    private fun onEditBillingAddress(userAddress: UserAddress) {
        listener?.onEditBillingAddress(userAddress)
    }

    private fun onEditShippingAddress(userAddress: UserAddress) {
        listener?.onEditShippingAddress(userAddress)
    }

    private fun onClickCompleteAccount() {
        listener?.onGotoCompleteAccount()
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
        fun onEditBillingAddress(userAddress: UserAddress)
        fun onEditShippingAddress(userAddress: UserAddress)
    }
}

private fun UserAddresses.isEmpty(): Boolean =
        billingAddresses.isEmpty() && shippingAddresses.isEmpty()

class BillingUserAddressViewModel(private val rawAddress: UserAddress, private val onEditAddress: (UserAddress) -> Unit,
                                  override val layout: Int = R.layout.account_address_billing, override val variable: Int = BR.model) : AutobindedViewModel {
    val address: UserAddressViewModel = UserAddressViewModel(rawAddress)

    fun onEditAddress() = onEditAddress(rawAddress)
}

class ShippingUserAddressViewModel(private val rawAddress: UserAddress, private val onEditAddress: (UserAddress) -> Unit,
                                   override val layout: Int = R.layout.account_address_shipping, override val variable: Int = BR.model) : AutobindedViewModel {
    val address: UserAddressViewModel = UserAddressViewModel(rawAddress)

    fun onEditAddress() = onEditAddress(rawAddress)
}

/* *********************************************
 * Manage complete and partial user addresses
 * *********************************************/

typealias UserAddressResult = Pair<UserAddresses, Throwable?>

private fun UserAddresses.toCompleteResult(): UserAddressResult = UserAddressResult(this, null)

private fun UserAddress.toPartialResult(throwable: Throwable): UserAddressResult {
    val userAddresses = UserAddresses(listOf(this), emptyList())
    return UserAddressResult(userAddresses, throwable)
}
