package com.intermarche.moninter.domain.account

import android.os.Parcelable
import com.intermarche.moninter.domain.account.Account.Country
import kotlinx.android.parcel.Parcelize

data class UserAddresses(val billingAddresses: List<UserAddress>,
                         val shippingAddresses: List<UserAddress>)

@Parcelize
data class UserAddress(
        val id: Int,
        val label: String,
        val isMainAddress: Boolean,
        val addressInfo: UserAddressInfo,
        val userInfo: UserInfo
) : Parcelable

@Parcelize
data class UserAddressInfo(
        val floor: Floor? = null,
        val building: String? = null,
        val mainAddress: String? = null,
        val postBox: String? = null,
        val cityName: String,
        val cityId: Int = 0,
        val zipCode: String,
        val country: Country,
        val isGroundFloor: Boolean = false,
        val isFlat: Boolean = false,
        val hasElevator: Boolean = false,
        val digiCode: String? = null,
        val adviceForDeliveryMan: String? = null
) : Parcelable

@Parcelize
data class UserInfo(
        val firstName: String,
        val lastName: String,
        val mobilePhoneNumber: String? = null,
        val homePhoneNumber: String? = null
) : Parcelable

enum class Floor (val serverValue: String){
    GROUND("rez de chaussée"),
    FLOOR_1("1er étage"),
    FLOOR_2("2ème étage"),
    FLOOR_3("3ème étage"),
    FLOOR_4("4ème étage"),
    FLOOR_5("5ème étage"),
    FLOOR_6("6ème étage"),
    FLOOR_7("7ème étage"),
    FLOOR_8("8ème étage"),
    FLOOR_9("9ème étage"),
    FLOOR_10_PLUS("10ème étage");

    companion object {
        private val floorPerServerValue =  values().associateBy { it.serverValue.toLowerCase() }
        fun fromServerValue(serverValue: String?): Floor? = serverValue?.let { floorPerServerValue[it.toLowerCase()] }
    }
}