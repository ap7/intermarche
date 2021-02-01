package com.intermarche.moninter.ui.checkout.recap

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.toFormattedAddress
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class OrderRecapAddressesViewHolder(val shippingAddress: UserAddress?, val pickUpAddress: UserAddress?, val billingAddress: BillingAddress?, override val layout: Int = R.layout.order_recap_addresses, override val variable: Int = BR.model) : AutobindedViewModel {
    val formattedShippingAddress = shippingAddress?.toFormattedAddress()
    val formattedPickUpAddress = pickUpAddress?.toFormattedAddress()
    val formattedBillingAddress = billingAddress?.toFormattedAddress()
}