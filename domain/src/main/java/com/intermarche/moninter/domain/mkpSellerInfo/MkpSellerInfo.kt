package com.intermarche.moninter.domain.mkpSellerInfo

data class MkpSellerInfo(
    val image: String?,
    val name: String,
    val rate: Double?,
    val evaluationsCount: Int?,
    val shippingCountry: String?,
    val description: String?,
    val returnPolicy: String?,
    val shippingMkpSellerInfoList: List<ShippingMkpSellerInfo> = emptyList()
)

data class ShippingMkpSellerInfo(
    val code: String,
    val label: String
)

data class MkpSellerEvaluation(
    val comment: String?,
    val name: String,
    val date: String?,
    val rating: Double
)

data class MkpSellerEvaluationResult(
    val totalCount: Int,
    val pageCount: Int,
    val evaluations: List<MkpSellerEvaluation>
)
