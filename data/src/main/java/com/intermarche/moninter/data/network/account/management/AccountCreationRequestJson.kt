package com.intermarche.moninter.data.network.account.management

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.account.entity.NewAccountJson
import com.intermarche.moninter.domain.account.Account

@Keep
data class AccountCreationRequestJson(
    @SerializedName("storeId") val storeId: String?,
    @SerializedName("identity") val identity: IdentityJson?,
    @SerializedName("credentials") val credentials: CredentialsJson?,
    @SerializedName("contact") val contact: ContactJson?,
    @SerializedName("optins") val optins: NewAccountJson.OptinsJson?,
    @SerializedName("optouts") val optouts: NewAccountJson.OptoutsJson?,
)

@Keep
data class IdentityJson(
    @SerializedName("type") val profileType: Account.ProfileType?,
    @SerializedName("title") val gender: String?,
    @SerializedName("firstName") val firstName: String?,
    @SerializedName("lastName") val lastName: String?,
    @SerializedName("birthdate") val birthdate: String?,
    @SerializedName("businessName") val businessName: String?,
    @SerializedName("siren") val siren: String?,
    @SerializedName("loyaltyCardId") val loyaltyCardId: String?,
    @SerializedName("createLoyaltyCard") val createLoyaltyCard: Boolean?,
    @SerializedName("nif") val nif: String?,
)

@Keep
data class CredentialsJson(
    @SerializedName("email") val email: String?,
    @SerializedName("password") val password: String?,
)

@Keep
data class ContactJson(
    @SerializedName("phoneNumber") val phoneNumber: String?,
    @SerializedName("mobileNumber") val mobileNumber: String?,
    @SerializedName("address") val addressJson: ContactAddressJson?,
)

@Keep
data class ContactAddressJson(
    @SerializedName("line1") val floor: String?,
    @SerializedName("line3") val address: String?,
    @SerializedName("line2") val building: String?,
    @SerializedName("line4") val sublocality: String?,
    @SerializedName("city") val city: String?,
    @SerializedName("country") val country: String?,
    @SerializedName("zipCode") val postalCode: String?,
)
