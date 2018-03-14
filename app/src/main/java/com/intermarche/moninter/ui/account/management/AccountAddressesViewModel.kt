package com.intermarche.moninter.ui.account.management

import android.arch.lifecycle.ViewModel
import android.content.Context
import android.databinding.ObservableArrayList
import android.databinding.ObservableBoolean
import android.databinding.ObservableField
import android.support.v7.widget.DividerItemDecoration
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddresses
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.checkout.shipping.UserAddressViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ListHeaderViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber

class AccountAddressesViewModelFactory(private val addressesRepository: UserAddressesRepository) {
    fun supply() = AccountAddressesViewModel(addressesRepository)
}

/**
 * Show user addresses (billing and shipping)
 */
class AccountAddressesViewModel(private val addressesRepository: UserAddressesRepository) : ViewModel() {

    /* *********************************************
     * Exposed
     * *********************************************/

    val isGlobalEmptyView = ObservableBoolean(false)
    val addressItems = ObservableArrayList<AutobindedViewModel>()
    val isLoading = ObservableBoolean(false)
    val error = ObservableField<EmptyStateViewModel>()

    fun onClickCompleteAccount() {
        listener?.onGotoCompleteAccount()
    }

    fun getDecorations(context: Context) = listOf(
            DividerItemDecoration(context, DividerItemDecoration.VERTICAL)
    )

    /* *********************************************
     * Presentation Business
     * *********************************************/
    private val compositeDisposable = CompositeDisposable()

    internal fun fetchData() {
        isLoading.set(true)
        error.set(null)

        compositeDisposable += addressesRepository.getUserAddresses()
                .subscribeOn(ItmSchedulers.io())
                .doFinally { isLoading.set(false) }
                .subscribe(
                        ::setUserAddresses,
                        ::setError
                )
    }

    private fun setError(throwable: Throwable) {
        Timber.e(throwable, "Error while fetching user addresses")
        error.set(EmptyStateViewModel(
                titleRes = throwable.toCommonErrorStringRes(),
                actionRes = R.string.retry,
                action = { fetchData() }
        ))
    }

    private fun setUserAddresses(userAddresses: UserAddresses) {
        isGlobalEmptyView.set(userAddresses.isEmpty())
        addressItems.clear()
        addressItems.add(ListHeaderViewModel(R.string.account_addresses_billing_address))
        addressItems.addAll(userAddresses.billingAddresses.map { BillingUserAddressViewModel(it, ::onEditBillingAddress) })
        addressItems.add(ListHeaderViewModel(R.string.account_addresses_delivery_addresses))
        if (userAddresses.shippingAddresses.isEmpty()) {
            addressItems.add(EmptyStateViewModel(
                    titleRes = string.account_addresses_no_delivery_address_title,
                    imageRes = drawable.img_address,
                    infoRes = string.account_addresses_no_delivery_address_desc
            ))
        } else {
            addressItems.addAll(userAddresses.shippingAddresses.map { ShippingUserAddressViewModel(it, ::onEditShippingAddress) })
        }
    }

    private fun onEditBillingAddress(userAddress: UserAddress) {
        listener?.onEditBillingAddress(userAddress)
    }

    private fun onEditShippingAddress(userAddress: UserAddress) {
        listener?.onEditShippingAddress(userAddress)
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