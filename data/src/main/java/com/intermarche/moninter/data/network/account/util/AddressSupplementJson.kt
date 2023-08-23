package com.intermarche.moninter.data.network.account.util

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.account.address.AddressSupplement

@Keep
data class AddressSupplementJson(
    @SerializedName("longitude") val longitude: Double?,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("supplements") val supplements: List<String>?,
    @SerializedName("checksum") val checksum: String?,
)

fun AddressSupplementJson.toDomainUnsafe(): AddressSupplement =
    AddressSupplement(
        longitude = longitude,
        latitude = latitude,
        supplements = supplements ?: emptyList(),
        checksum = checksum!!,
    )
