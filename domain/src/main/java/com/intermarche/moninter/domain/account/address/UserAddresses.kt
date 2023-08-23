package com.intermarche.moninter.domain.account.address

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.account.Account.Country
import kotlinx.parcelize.Parcelize

data class UserAddresses(
    @Deprecated("Use Account's nested address instead") val billingAddresses: List<UserAddress>,
    val shippingAddresses: List<UserAddress>,
)

@Parcelize
@Keep
data class BillingAddress(
    val id: Int,
    val address: String,
    val zipCode: String,
    val city: String,
    val country: Country,
    val building: String?,
    val sublocality: String?,
    val floor: Floor?,
) : Parcelable

@Parcelize
@Keep
data class UserAddress(
    val id: Int = ID_ADDRESS_IN_CREATION,
    val label: String,
    val isMainAddress: Boolean,
    val addressInfo: UserAddressInfo,
    val userInfo: UserInfo,
) : Parcelable {
    companion object {
        const val ID_ADDRESS_IN_CREATION = 0
    }

    fun asTwoLines() = "${addressInfo.mainAddress}\n${addressInfo.zipCode} ${addressInfo.cityName}"
    fun asOneLine() = "${addressInfo.mainAddress} ${addressInfo.zipCode} ${addressInfo.cityName}"
    fun asAutocompleteInput() = "${addressInfo.mainAddress} ${addressInfo.zipCode}"
}

@Parcelize
@Keep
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
    val adviceForDeliveryMan: String? = null,
    val checksum: String? = null,
    val isValid: Boolean = false,
    val ignoreValidation: Boolean? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
) : Parcelable

@Parcelize
@Keep
data class UserInfo(
    val firstName: String,
    val lastName: String,
    val mobilePhoneNumber: String? = null,
    val homePhoneNumber: String? = null,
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
    FLOOR_10_PLUS,
}

fun BillingAddress.toUserAddressTemplate(): UserAddress =
    UserAddress(
        label = "",
        isMainAddress = true,
        userInfo = UserInfo(
            firstName = "",
            lastName = "",
            mobilePhoneNumber = null,
            homePhoneNumber = null,
        ),
        addressInfo = UserAddressInfo(
            floor = this.floor,
            cityName = this.city,
            zipCode = this.zipCode,
            adviceForDeliveryMan = null,
            digiCode = null,
            hasElevator = false,
            isFlat = false,
            isGroundFloor = true,
            country = this.country,
            postBox = this.sublocality,
            mainAddress = this.address,
            building = this.building,
        ),
    )
