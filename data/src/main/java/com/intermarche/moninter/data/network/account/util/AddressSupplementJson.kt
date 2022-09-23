package com.intermarche.moninter.data.network.account.util

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class AddressSupplementJson(
    @SerializedName("longitude") val longitude: Double?,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("supplements") val supplements: List<String>?
)
