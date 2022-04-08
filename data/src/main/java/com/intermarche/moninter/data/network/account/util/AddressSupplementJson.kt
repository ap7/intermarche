package com.intermarche.moninter.data.network.account.util

import com.google.gson.annotations.SerializedName

data class AddressSupplementJson(
    @SerializedName("longitude") val longitude: Double?,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("supplements") val supplements: List<String>?
)
