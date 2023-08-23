package com.intermarche.moninter.domain.mkpsellerinfo

import androidx.annotation.Keep

@Keep
data class MkpSellerInfo(
    val image: String?,
    val name: String,
    val rate: Double?,
    val evaluationsCount: Int?,
    val shippingCountry: String?,
    val description: String?,
    val returnPolicy: String?,
    val shippingMkpSellerInfoList: List<ShippingMkpSellerInfo> = emptyList(),
    val offersCount: Int?,
)

@Keep
data class ShippingMkpSellerInfo(
    val code: String,
    val label: String,
)

@Keep
data class MkpSellerEvaluation(
    val comment: String?,
    val name: String,
    val date: String?,
    val rating: Double,
)

@Keep
data class MkpSellerEvaluationResult(
    val totalCount: Int,
    val pageCount: Int,
    val evaluations: List<MkpSellerEvaluation>,
)
