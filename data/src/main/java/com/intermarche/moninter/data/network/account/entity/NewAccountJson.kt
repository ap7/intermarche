package com.intermarche.moninter.data.network.account.entity

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.account.management.UserAddressesJson
import com.intermarche.moninter.domain.account.Account

@Keep
data class NewAccountJson(
    @SerializedName("id") val userId: String? = null,
    @SerializedName("selectedStoreId") val storeId: String? = null,
    @SerializedName("type") val profileType: Account.ProfileType? = null,
    @SerializedName("title") val gender: String? = null,
    @SerializedName("firstName") val firstName: String? = null,
    @SerializedName("lastName") val lastName: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("phoneNumber") val phoneNumber: String? = null,
    @SerializedName("mobileNumber") val mobileNumber: String? = null,
    @SerializedName("address") val accountAddress: NewAddressJson? = null,
    @SerializedName("birthdate") val birthdate: String? = null,
    @SerializedName("loyaltyCard") val loyaltyCard: LoyaltyCardJson? = null,
    @SerializedName("optins") val optins: OptinsJson? = null,
    @SerializedName("optouts") val optouts: OptoutsJson? = null,
    @SerializedName("nif") val nif: String? = null,
    @SerializedName("siren") val siren: String? = null,
    @SerializedName("companyName") val companyName: String? = null,
    @SerializedName("verifiedClient") val verifiedClient: Boolean? = false,
    @SerializedName("rcuId") val rcuId: String? = null,
) {
    @Keep
    data class LoyaltyCardJson(
        @SerializedName("cardNumber") val cardNumber: String?,
        @SerializedName("type") val type: String?,
        @SerializedName("status") val status: Int?,
    )

    @Keep
    data class NewAddressJson(
        @SerializedName("id") val id: Int? = null,
        @SerializedName("isMainAddress") val isMainAddress: Boolean? = null,
        @SerializedName("type") val type: AddressType? = null,
        @SerializedName("line1") val floor: String? = null,
        @SerializedName("line3") val address: String? = null,
        @SerializedName("line2") val building: String? = null,
        @SerializedName("line4") val sublocality: String? = null,
        @SerializedName("city") val city: String? = null,
        @SerializedName("country") val country: String? = null,
        @SerializedName("postalCode") val postalCode: String? = null,
        @SerializedName("label") val label: String? = null,
        @SerializedName("checksum") val checksum: String? = null,
        @SerializedName("ignoreValidation") val ignoreValidation: Boolean? = null,
        @SerializedName("deliveryNote") val deliveryNote: String? = null,
        @SerializedName("phoneNumber") val phoneNumber: String? = null,
        @SerializedName("mobilePhoneNumber") val mobilePhoneNumber: String? = null,
        @SerializedName("doorCode") val doorCode: String? = null,
        @SerializedName("elevator") val hasElevator: Boolean? = null,
        @SerializedName("coordinates") val coordinates: AddressCoordinatesJson? = null,
        @SerializedName("apartment") val isFlat: Boolean? = null,
        @SerializedName("validity") val validity: UserAddressesJson.ValidityJson? = null,
        @SerializedName("lastName") val lastName: String? = null,
        @SerializedName("firstName") val firstName: String? = null,
        @SerializedName("floor") val floorNumber: Int? = null,
    )

    data class AddressCoordinatesJson(
        @SerializedName("latitude") val latitude: Double?,
        @SerializedName("longitude") val longitude: Double?,
    )

    @Keep
    data class OptinsJson(
        @SerializedName("smsItm") val smsItm: Boolean?,
        @SerializedName("emailItm") val emailItm: Boolean?,
        @SerializedName("smsPartners") val smsPartners: Boolean?,
        @SerializedName("emailPartners") val emailPartners: Boolean?,
        @SerializedName("prefSES") val prefSES: Boolean?,
        @SerializedName("mail") val mail: Boolean?,
    )

    @Keep
    data class OptoutsJson(
        @SerializedName("commercialRequest") val commercialRequest: Boolean?,
        @SerializedName("webNavigation") val webNavigation: Boolean?,
        @SerializedName("digitalCrm") val digitalCrm: Boolean?,
    )

    @Keep
    enum class AddressType {
        BILLING, DELIVERY
    }
}
