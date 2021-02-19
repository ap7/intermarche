package com.intermarche.moninter.ui.checkout.recap

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import java.util.Locale


class OrderRecapAddressesViewHolder(firstName: String?, lastName: String?, val shippingAddress: UserAddress?, val pickUpAddress: Store?, val billingAddress: BillingAddress?, val isSectionHeaderVisible: Boolean = false) : AutobindedViewModel {
    override val layout: Int = R.layout.order_recap_addresses
    override val variable: Int = BR.model
    val formattedShippingAddress = shippingAddress?.toFormattedAddress()
    val formattedPickUpAddress = pickUpAddress?.toFormattedAddress()
    val formattedBillingAddress = billingAddress?.toFormattedAddress(firstName, lastName)
}


fun UserAddress.toFormattedAddress() =
        "${userInfo.lastName} ${userInfo.firstName}\n${addressInfo.mainAddress}\n${addressInfo.zipCode} ${addressInfo.cityName}".toUpperCase(Locale.getDefault())

fun Store.toFormattedAddress(): String {
    val title = "$modelLabel ${address.townLabel}"
    val addressString = address.apply {
        (address?.let { it + "\n" } ?: "") +
                (additionalAddress?.let { it + "\n" } ?: "") +
                "${postCode ?: ""} ${townLabel ?: ""}"
    }
    return "$title\n$addressString".toUpperCase(Locale.getDefault())
}

fun BillingAddress.toFormattedAddress(firstName: String?, lastName: String?): String {
    val address = if (firstName != null && lastName != null) {
        "$lastName $firstName\n$address\n$zipCode $city"
    } else {
        "$address\n$zipCode $city"
    }
    return address.toUpperCase(Locale.getDefault())
}
