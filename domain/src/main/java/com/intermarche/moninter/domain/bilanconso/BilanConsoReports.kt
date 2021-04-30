package com.intermarche.moninter.domain.bilanconso

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class BilanConsoReports(
        val score: List<BilanConsoReportEntry>) : Parcelable

@Parcelize
data class BilanConsoReportEntry(
        val id: String,
        val value: Double,
        val totalQuantity: Int,
        val products: List<BilanConsoReportProduct>
) : Parcelable

@Parcelize
data class BilanConsoReportProduct(
        val productId: String,
        val quantity: Int
) : Parcelable

