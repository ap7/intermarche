package com.intermarche.moninter.domain.bilanconso

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class BilanConsoReports(
    val customScore: Boolean,
    val reports: List<BilanConsoReportType>,
    val isUpToDate: Boolean,
    val updatedDate: Long?,
) : Parcelable {
    enum class ReportType {
        SCORE,
        FRANCE,
        BIO,
        ENVIRONMENT,
        ANIMAL,
        FAIR,
        ADDITIVES,
    }
}

@Keep
@Parcelize
data class BilanConsoReportType(
    val type: BilanConsoReports.ReportType,
    val reports: List<BilanConsoReportEntry>,
) : Parcelable

@Keep
@Parcelize
data class BilanConsoReportEntry(
    val id: String,
    val value: Double,
    val totalQuantity: Int,
    val products: List<BilanConsoReportProduct>,
) : Parcelable

@Keep
@Parcelize
data class BilanConsoReportProduct(
    val productId: String,
    val quantity: Int,
) : Parcelable

fun BilanConsoReports.getReportType(type: BilanConsoReports.ReportType) =
    reports.first { it.type == type }
