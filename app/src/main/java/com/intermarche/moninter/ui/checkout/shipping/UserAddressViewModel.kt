package com.intermarche.moninter.ui.checkout.shipping

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Floor
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.utils.nullIfEmpty

/**
 * ViewModel that represents a DeliveryAddress.
 */
class UserAddressViewModel(val rawAddress: UserAddress) {
    val title = rawAddress.label
    val floor = rawAddress.addressInfo.floor?.resId
    val building = rawAddress.addressInfo.building.nullIfEmpty()
    val address = rawAddress.addressInfo.mainAddress.nullIfEmpty()
    val postbox = rawAddress.addressInfo.postBox.nullIfEmpty()

    val city = "${rawAddress.addressInfo.zipCode} ${rawAddress.addressInfo.cityName}"
    val country =  rawAddress.addressInfo.country.label
}

private val Floor.resId: Int
    get() = when(this) {
        Floor.GROUND -> R.string.ground_floor
        Floor.FLOOR_1 -> R.string.floor_1
        Floor.FLOOR_2 -> R.string.floor_2
        Floor.FLOOR_3 -> R.string.floor_3
        Floor.FLOOR_4 -> R.string.floor_4
        Floor.FLOOR_5 -> R.string.floor_5
        Floor.FLOOR_6 -> R.string.floor_6
        Floor.FLOOR_7 -> R.string.floor_7
        Floor.FLOOR_8 -> R.string.floor_8
        Floor.FLOOR_9 -> R.string.floor_9
        Floor.FLOOR_10_PLUS -> R.string.floor_10
    }