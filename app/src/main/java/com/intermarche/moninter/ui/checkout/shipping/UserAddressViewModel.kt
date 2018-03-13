package com.intermarche.moninter.ui.checkout.shipping

import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.utils.nullIfEmpty

/**
 * ViewModel that represents a DeliveryAddress.
 */
open class UserAddressViewModel(val rawAddress: UserAddress) {
    val title = rawAddress.label
    val part1 = rawAddress.addressInfo.address1.nullIfEmpty()
    val part2 = rawAddress.addressInfo.address2.nullIfEmpty()
    val address = rawAddress.addressInfo.address3.nullIfEmpty()
    val part4 = rawAddress.addressInfo.address4.nullIfEmpty()

    val city = "${rawAddress.addressInfo.zipCode} ${rawAddress.addressInfo.cityName}"
    val country =  rawAddress.addressInfo.country.label
}