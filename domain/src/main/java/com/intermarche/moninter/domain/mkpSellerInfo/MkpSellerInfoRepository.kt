package com.intermarche.moninter.domain.mkpSellerInfo

interface MkpSellerInfoRepository {
    suspend fun getMkpSellerInfo(sellerId: String): Result<MkpSellerInfo>
    suspend fun getMkpSellerEvaluation(
        sellerId: String,
        page: Int
    ): Result<MkpSellerEvaluationResult>
}
