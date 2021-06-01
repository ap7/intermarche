package com.intermarche.moninter.data.network.bilanconso

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.bilanconso.BilanConsoReportEntry
import com.intermarche.moninter.domain.bilanconso.BilanConsoReportProduct
import com.intermarche.moninter.domain.bilanconso.BilanConsoReportType
import com.intermarche.moninter.domain.bilanconso.BilanConsoReports

data class BilanConsoReportEntryJson(
        @SerializedName("id") val id: String,
        @SerializedName("value") val value: Double,
        @SerializedName("totalQuantity") val totalQuantity: Int,
        @SerializedName("products") val products: List<BilanConsoReportProductJson>?
)

fun HashMap<String, List<BilanConsoReportEntryJson>>.toDomain(): ArrayList<BilanConsoReportType> {
    return arrayListOf<BilanConsoReportType>().apply {
        addAll(entries.map {
            BilanConsoReportType(getReportTypeFromId(it.key), it.value.toDomain())
        })
    }
}

fun getReportTypeFromId(id: String): BilanConsoReports.ReportType {
    return when (id) {
        "withoutAdditives" -> BilanConsoReports.ReportType.ADDITIVES
        "originFrance" -> BilanConsoReports.ReportType.FRANCE
        "organic" -> BilanConsoReports.ReportType.BIO
        "environment" -> BilanConsoReports.ReportType.ENVIRONMENT
        "animalWelfare" -> BilanConsoReports.ReportType.ANIMAL
        "fairTrade" -> BilanConsoReports.ReportType.FAIR
        else -> BilanConsoReports.ReportType.SCORE
    }
}

fun BilanConsoReportEntryJson.toDomain() = BilanConsoReportEntry(id, value, totalQuantity,
        products?.map { productJson -> productJson.toDomain() } ?: arrayListOf())

fun List<BilanConsoReportEntryJson>?.toDomain() : List<BilanConsoReportEntry> {
    return this?.let {
       it.map { it.toDomain() }
    } ?: kotlin.run {
        listOf<BilanConsoReportEntry>()
    }
}

data class BilanConsoReportProductJson(
        @SerializedName("productId") val productId: String,
        @SerializedName("quantity") val quantity: Int
)

fun BilanConsoReportProductJson.toDomain() = BilanConsoReportProduct(productId, quantity)

