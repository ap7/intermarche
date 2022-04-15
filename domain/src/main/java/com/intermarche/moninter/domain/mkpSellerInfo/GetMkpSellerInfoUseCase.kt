package com.intermarche.moninter.domain.mkpSellerInfo

class GetMkpSellerInfoUseCase(private val repository: MkpSellerInfoRepository) {
    suspend fun getMkpSellerInfo(sellerId: String): Result<MkpSellerInfo> =
        repository.getMkpSellerInfo(sellerId)
}
