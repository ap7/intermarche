package com.intermarche.moninter.domain.account

import android.os.Parcelable
import com.intermarche.moninter.domain.account.Account.Country
import kotlinx.android.parcel.Parcelize

data class UserAddresses(
        @Deprecated("Use Account's nested address instead") val billingAddresses: List<UserAddress>,
        val shippingAddresses: List<UserAddress>)

/**
 * A user address that is (maybe) delivered in shipping by the current store.
 */
data class CandidateUserAddress(val userAddress: UserAddress, val isDelivered: Boolean)

@Parcelize
data class BillingAddress(val address: String,
                          val zipCode: String,
                          val city: String,
                          val country: Country,
                          val building: String?,
                          val sublocality: String?,
                          val floor: Floor?) : Parcelable

@Parcelize
data class UserAddress(
        val id: Int = ID_ADDRESS_IN_CREATION,
        val label: String,
        val isMainAddress: Boolean,
        val addressInfo: UserAddressInfo,
        val userInfo: UserInfo
) : Parcelable {
    companion object {
        const val ID_ADDRESS_IN_CREATION = 0
    }
}

fun UserAddress.toFormattedAddress() = "$label\n${addressInfo.mainAddress}\n${addressInfo.zipCode} ${addressInfo.cityName}"

fun BillingAddress.toFormattedAddress() = "$building\n$address\n$zipCode $city"

@Parcelize
data class UserAddressInfo(
        val floor: Floor? = null,
        val building: String? = null,
        val mainAddress: String? = null,
        val postBox: String? = null,
        val cityName: String,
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

enum class Floor {
    GROUND,
    FLOOR_1,
    FLOOR_2,
    FLOOR_3,
    FLOOR_4,
    FLOOR_5,
    FLOOR_6,
    FLOOR_7,
    FLOOR_8,
    FLOOR_9,
    FLOOR_10_PLUS;
}
