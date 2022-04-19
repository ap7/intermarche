package com.intermarche.moninter.data.mkpSellerpInfo

import com.intermarche.moninter.data.mkpSellerpInfo.data.toDomain
import com.intermarche.moninter.data.mkpSellerpInfo.data.toMkpSellerEvaluationResult
import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.domain.mkpSellerInfo.MkpSellerEvaluationResult
import com.intermarche.moninter.domain.mkpSellerInfo.MkpSellerInfo
import com.intermarche.moninter.domain.mkpSellerInfo.MkpSellerInfoRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MkpSellerRepositoryImpl(
    private val api: MkpSellerInfoApi,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : MkpSellerInfoRepository {

    override suspend fun getMkpSellerInfo(sellerId: String): Result<MkpSellerInfo> {
        return withContext(backgroundDispatcher) {
            executeSafeApiCall {
                api.getSellerInformation(sellerId).mkpSellerInfo
            }.mapCatching {
                it?.toDomain() ?: throw NoSuchElementException()
            }
        }
    }

    override suspend fun getMkpSellerEvaluation(
        sellerId: String,
        page: Int
    ): Result<MkpSellerEvaluationResult> {
        return withContext(backgroundDispatcher) {
            executeSafeApiCall {
                api.getMkpSellerEvaluation(sellerId, page = page).toMkpSellerEvaluationResult()
            }
        }
    }
}
