package com.intermarche.moninter.data.network.store.delivery

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class PdvAddressesEligibilityRequestJson(
    @SerializedName("addresses") val addresses: List<AddressInfoJson>,
)

@Keep
data class PdvAddressesEligibilityResponseJson(
    @SerializedName("addresses") val addresses: List<PdvAddressesEligibilityJson>,
)

@Keep
data class AddressInfoJson(
    @SerializedName("id") val id: Int,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("latitude") val latitude: Double,
)

@Keep
data class PdvAddressesEligibilityJson(
    @SerializedName("id") val id: Int,
    @SerializedName("eligible") val isEligible: Boolean,
)
