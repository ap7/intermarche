package com.intermarche.moninter.ui.checkout.shipping

import android.view.View
import androidx.databinding.ObservableBoolean
import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

/**
 * Delivery address with availability information and selected state.
 */
class SelectableShippingAddressViewModel(
        private val rawAddress: UserAddress,
        val isAvailable: Boolean,
        private val parentViewModel: SelectShippingAddressViewModel): AutobindedViewModel {
    override val layout: Int = R.layout.delivery_shipping_address_cell
    override val variable: Int = BR.model


    val address = UserAddressViewModel(rawAddress)

    var isSelected = ObservableBoolean(false)

    fun onClick(view: View?) {
        if (isAvailable) {
            parentViewModel.onSelect(rawAddress)
        }
    }

    fun onClickEdit(view: View?) {
        parentViewModel.onEdit(rawAddress)
    }
}