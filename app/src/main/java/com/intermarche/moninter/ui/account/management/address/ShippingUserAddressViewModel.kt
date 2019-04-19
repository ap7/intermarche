package com.intermarche.moninter.ui.account.management.address

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.ui.checkout.shipping.UserAddressViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class ShippingUserAddressViewModel(private val rawAddress: UserAddress, private val onEditAddress: (UserAddress) -> Unit,
                                   override val layout: Int = R.layout.account_address_shipping, override val variable: Int = BR.model) : AutobindedViewModel {
    val address: UserAddressViewModel = UserAddressViewModel(rawAddress)
    val isFavouriteStarVisible = rawAddress.isMainAddress

    fun onEditAddress() = onEditAddress(rawAddress)
}