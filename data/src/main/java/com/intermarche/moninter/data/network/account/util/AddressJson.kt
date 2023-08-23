package com.intermarche.moninter.data.network.account.util

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.account.address.AddressAutoComplete
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.storeLocator.data.StoreAutoCompleteAddress
import com.intermarche.moninter.domain.store.storeLocator.data.StoreAutoCompleteAddressType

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
    @SerializedName("type") val type: String?,
    @SerializedName("streetNumberList") val streetNumberList: List<String>?,
)

fun AddressJson.toAddressAutoComplete() = kotlin.runCatching {
    if (validStreetNumber) {
        AddressAutoComplete(
            postalCode = postalCode!!,
            city = city!!,
            streetNumber = if (streetNumber.isNullOrBlank() && streetNumberList?.size == 1) {
                streetNumberList.first()
            } else {
                streetNumber!!
            },
            streetName = streetName!!,
            country = country!!,
            streetId = streetId!!,
            longitude = longitude,
            latitude = latitude,
            checksum = checksum!!,
            locality = locality,
            streetNumberList = streetNumberList ?: emptyList(),
        )
    } else {
        null
    }
}.getOrNull()

fun AddressJson.toStoreStoreAutoCompleteAddress() = kotlin.runCatching {
    val latLon = if (longitude != null && latitude != null) {
        LatLon(latitude = latitude, longitude = longitude)
    } else {
        null
    }
    StoreAutoCompleteAddress(
        name = label!!,
        zipCode = postalCode!!,
        city = city,
        locality = locality,
        latLon = latLon,
        identifier = streetId,
        type = type?.let { StoreAutoCompleteAddressType.valueOf(type) },
        streetNumber = streetNumber,
    )
}.getOrNull()

fun AddressAutoComplete.toAddressJson() = AddressJson(
    postalCode = postalCode,
    city = city,
    streetNumber = streetNumber,
    streetName = streetName,
    label = null,
    country = country,
    validStreetNumber = false,
    streetId = streetId,
    longitude = longitude,
    latitude = latitude,
    checksum = checksum,
    locality = locality,
    type = null,
    streetNumberList = streetNumberList,
)
