package com.intermarche.moninter.data.network.bilanconso

import com.google.gson.annotations.SerializedName

data class BilanConsoReportsJson(
        @SerializedName("score") val score: List<BilanConsoReportEntryJson>)


data class BilanConsoReportEntryJson(
        @SerializedName("id") val id: String,
        @SerializedName("value") val value: Double,
        @SerializedName("totalQuantity") val totalQuantity: Int,
        @SerializedName("products") val products: List<BilanConsoReportProductJson>
)

data class BilanConsoReportProductJson(
        @SerializedName("productId") val productId: String,
        @SerializedName("quantity") val quantity: Int
)


