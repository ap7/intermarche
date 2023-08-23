package com.intermarche.moninter.data.network.bilanconso

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.bilanconso.BilanConsoReportEntry
import com.intermarche.moninter.domain.bilanconso.BilanConsoReportProduct
import com.intermarche.moninter.domain.bilanconso.BilanConsoReportType
import com.intermarche.moninter.domain.bilanconso.BilanConsoReports

@Keep
data class BilanConsoReportsJson(
    @SerializedName("score") val score: List<BilanConsoReportEntryJson>,
    @SerializedName("originFrance") val originFrance: List<BilanConsoReportEntryJson>?,
    @SerializedName("organic") val organic: List<BilanConsoReportEntryJson>?,
    @SerializedName("environment") val environment: List<BilanConsoReportEntryJson>?,
    @SerializedName("animalWelfare") val animalWelfare: List<BilanConsoReportEntryJson>?,
    @SerializedName("fairTrade") val fairTrade: List<BilanConsoReportEntryJson>?,
    @SerializedName("withoutAdditives") val withoutAdditives: List<BilanConsoReportEntryJson>?,
    @SerializedName("customScore") val customScore: Boolean?,
    @SerializedName("isUpToDate") val isUpToDate: Boolean?,
    @SerializedName("bcUpdatedDate") val bcUpdatedDate: Long?,
)

@Keep
data class BilanConsoReportEntryJson(
    @SerializedName("id") val id: String,
    @SerializedName("value") val value: Double,
    @SerializedName("totalQuantity") val totalQuantity: Int,
    @SerializedName("products") val products: List<BilanConsoReportProductJson>?,
)

fun BilanConsoReportsJson.toDomain(): BilanConsoReports {
    val listReports = arrayListOf<BilanConsoReportType>()
    listReports.add(BilanConsoReportType(BilanConsoReports.ReportType.SCORE, score.toDomain()))
    originFrance?.let {
        listReports.add(BilanConsoReportType(BilanConsoReports.ReportType.FRANCE, it.toDomain()))
    }
    organic?.let {
        listReports.add(BilanConsoReportType(BilanConsoReports.ReportType.BIO, it.toDomain()))
    }
    environment?.let {
        listReports.add(
            BilanConsoReportType(
                BilanConsoReports.ReportType.ENVIRONMENT,
                it.toDomain(),
            ),
        )
    }
    animalWelfare?.let {
        listReports.add(BilanConsoReportType(BilanConsoReports.ReportType.ANIMAL, it.toDomain()))
    }
    fairTrade?.let {
        listReports.add(BilanConsoReportType(BilanConsoReports.ReportType.FAIR, it.toDomain()))
    }
    withoutAdditives?.let {
        listReports.add(BilanConsoReportType(BilanConsoReports.ReportType.ADDITIVES, it.toDomain()))
    }
    return BilanConsoReports(customScore ?: false, listReports, isUpToDate ?: true, bcUpdatedDate)
}

fun BilanConsoReportEntryJson.toDomain() = BilanConsoReportEntry(
    id,
    value,
    totalQuantity,
    products?.map { productJson -> productJson.toDomain() } ?: arrayListOf(),
)

fun List<BilanConsoReportEntryJson>?.toDomain(): List<BilanConsoReportEntry> {
    return this?.let {
        it.map { it.toDomain() }
    } ?: kotlin.run {
        listOf<BilanConsoReportEntry>()
    }
}

@Keep
data class BilanConsoReportProductJson(
    @SerializedName("productId") val productId: String,
    @SerializedName("quantity") val quantity: Int,
)

fun BilanConsoReportProductJson.toDomain() = BilanConsoReportProduct(productId, quantity)
