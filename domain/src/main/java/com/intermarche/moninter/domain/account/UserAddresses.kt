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
        val address1: String? = null,
        val address2: String? = null,
        val address3: String? = null,
        val address4: String? = null,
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