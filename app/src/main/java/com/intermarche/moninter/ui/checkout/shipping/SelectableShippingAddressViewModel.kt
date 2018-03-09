package com.intermarche.moninter.ui.checkout.shipping

import android.databinding.ObservableBoolean
import com.intermarche.moninter.domain.account.UserAddress

/**
 * Delivery address with availability information and selected state.
 */
class SelectableShippingAddressViewModel(private val rawAddress: UserAddress,
                                         private val onSelect: (UserAddress) -> Unit) {

    val address = UserAddressViewModel(rawAddress)

    var isAvailable = ObservableBoolean(true)
    var isSelected = ObservableBoolean(false)

    fun onClick() = onSelect(rawAddress)
}