package com.intermarche.moninter.ui.checkout.shipping

import androidx.databinding.ObservableBoolean
import com.intermarche.moninter.domain.account.UserAddress

/**
 * Delivery address with availability information and selected state.
 */
class SelectableShippingAddressViewModel(private val rawAddress: UserAddress,
                                         val isAvailable: Boolean,
                                         private val onSelect: (UserAddress) -> Unit) {

    val address = UserAddressViewModel(rawAddress)

    var isSelected = ObservableBoolean(false)

    fun onClick() = if (isAvailable) onSelect(rawAddress) else Unit
}