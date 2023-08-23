package com.intermarche.moninter.domain.mkpsellerinfo

class GetMkpSellerInfoUseCase(private val repository: MkpSellerInfoRepository) {
    suspend fun getMkpSellerInfo(sellerId: String): Result<MkpSellerInfo> =
        repository.getMkpSellerInfo(sellerId)
}

class GetMkpSellerEvaluationsUseCase(private val repository: MkpSellerInfoRepository) {
    suspend fun getMkpSellerEvaluations(
        sellerId: String,
        page: Int,
    ): Result<MkpSellerEvaluationResult> = repository.getMkpSellerEvaluation(sellerId, page)
}
