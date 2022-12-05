package com.intermarche.moninter.data.network.account.entity

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class NewAccountJson(
    @SerializedName("id") val userId: String?,
    @SerializedName("selectedStoreId") val storeId: String?,
    @SerializedName("type") val profileType: ProfileType?,
    @SerializedName("title") val gender: String?,
    @SerializedName("firstName") val firstName: String?,
    @SerializedName("lastName") val lastName: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("phoneNumber") val phoneNumber: String?,
    @SerializedName("mobileNumber") val mobileNumber: String?,
    @SerializedName("address") val accountAddress: NewAddressJson?,
    @SerializedName("birthdate") val birthdate: String?,
    @SerializedName("loyaltyCard") val loyaltyCard: LoyaltyCardJson?,
    @SerializedName("optins") val optins: OptinsJson?,
    @SerializedName("optouts") val optouts: OptoutsJson?,
    @SerializedName("nif") val nif: String?,
    @SerializedName("siren") val siren: String?,
    @SerializedName("companyName") val companyName: String?
) {
    @Keep
    data class LoyaltyCardJson(
        @SerializedName("cardNumber") val cardNumber: String?,
        @SerializedName("type") val type: String?,
        @SerializedName("status") val status: Int?,
    )

    @Keep
    data class NewAddressJson(
        @SerializedName("id") val id: String?,
        @SerializedName("isMainAddress") val isMainAddress: Boolean?,
        @SerializedName("type") val type: AddressType?,
        @SerializedName("line1") val floor: String?,
        @SerializedName("line3") val address: String?,
        @SerializedName("line2") val building: String?,
        @SerializedName("line4") val sublocality: String?,
        @SerializedName("city") val city: String?,
        @SerializedName("country") val country: String?,
        @SerializedName("postalCode") val postalCode: String?
    )

    @Keep
    data class OptinsJson(
        @SerializedName("smsItm") val smsItm: Boolean?,
        @SerializedName("emailItm") val emailItm: Boolean?,
        @SerializedName("smsPartners") val smsPartners: Boolean?,
        @SerializedName("emailPartners") val emailPartners: Boolean?,
        @SerializedName("prefSES") val prefSES: Boolean?,
        @SerializedName("mail") val mail: Boolean?
    )

    @Keep
    data class OptoutsJson(
        @SerializedName("commercialRequest") val commercialRequest: Boolean?,
        @SerializedName("webNavigation") val webNavigation: Boolean?,
        @SerializedName("digitalCrm") val digitalCrm: Boolean?
    )

    @Keep
    enum class AddressType {
        BILLING, DELIVERY
    }

    @Keep
    enum class ProfileType {
        LEGAL, NATURAL, INCOMPLETE
    }
}
