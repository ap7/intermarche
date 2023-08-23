package com.intermarche.moninter.data.network.store

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class StoreAutocompleteResponseJson(
    @SerializedName("storeInfoList") val storeInfoList: List<StoreAutocompleteJson>,
)

@Keep
data class StoreAutocompleteJson(
    @SerializedName("storeId") val storeId: String,
    @SerializedName("modelLabel") val modelLabel: String?,
    @SerializedName("tradeNameLabel") val tradeNameLabel: String,
    @SerializedName("address") val address: AddressAutocompleteJson,
) {

    @Keep
    data class AddressAutocompleteJson(
        @SerializedName("catchmentArea") val catchmentArea: String?,
        @SerializedName("address") val address: String,
        @SerializedName("additionalAddress") val additionalAddress: String?,
        @SerializedName("postCode") val postCode: String,
        @SerializedName("longitude") val longitude: String,
        @SerializedName("latitude") val latitude: String,
        @SerializedName("townLabel") val townLabel: String,
        @SerializedName("typeAddress") val typeAddress: Int,
        @SerializedName("source") val source: String,
        @SerializedName("score") val score: Double,
        @SerializedName("sourceGPS") val sourceGPS: String,
    )
}
