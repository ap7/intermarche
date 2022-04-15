package com.intermarche.moninter.data.sellerpage

import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.data.sellerpage.data.toDomain
import com.intermarche.moninter.domain.mkpSellerInfo.MkpSellerInfo
import com.intermarche.moninter.domain.mkpSellerInfo.MkpSellerInfoRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MkpSellerRepositoryImpl(
    private val api: MkpSellerInfoApi,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) :
    MkpSellerInfoRepository {

    override suspend fun getMkpSellerInfo(sellerId: String): Result<MkpSellerInfo> {
        return withContext(backgroundDispatcher) {
            executeSafeApiCall {
                api.getSellerInformation(sellerId).mkpSellerInfo
            }.mapCatching {
                it?.toDomain() ?: throw NoSuchElementException()
            }
        }
    }
}
