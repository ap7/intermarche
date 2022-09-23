package com.intermarche.moninter.data.network.account.util

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.account.AddressAutoComplete

@Keep
data class AddressJson(
    @SerializedName("postalCode") val postalCode: String?,
    @SerializedName("city") val city: String?,
    @SerializedName("streetNumber") val streetNumber: String?,
    @SerializedName("streetName") val streetName: String?,
    @SerializedName("label") val label: String?,
    @SerializedName("country") val country: String?,
    @SerializedName("validStreetNumber") val validStreetNumber: Boolean,
    @SerializedName("streetId") val streetId: String?,
    @SerializedName("longitude") val longitude: Double?,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("checksum") val checksum: String?,
    @SerializedName("locality") val locality: String?,
    @SerializedName("streetNumberList") val streetNumberList: List<String>?
)

fun AddressJson.toAddressAutoComplete() = kotlin.runCatching {
    if (validStreetNumber) {
        AddressAutoComplete(
            postalCode = postalCode!!,
            city = city!!,
            streetNumber = if (streetNumber.isNullOrBlank() && streetNumberList?.size == 1) {
                streetNumberList.first()
            } else streetNumber!!,
            streetName = streetName!!,
            country = country!!,
            streetId = streetId!!,
            longitude = longitude,
            latitude = latitude,
            checksum = checksum!!,
            locality = locality,
            streetNumberList = streetNumberList ?: emptyList()
        )
    } else null
}.getOrNull()
