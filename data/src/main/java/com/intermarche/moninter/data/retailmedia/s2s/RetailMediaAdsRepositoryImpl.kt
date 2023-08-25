package com.intermarche.moninter.data.retailmedia.s2s

import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.data.retailmedia.s2s.network.RetailMediaAdsApi
import com.intermarche.moninter.data.retailmedia.s2s.network.toDomainQuadriptique
import com.intermarche.moninter.data.retailmedia.s2s.network.toDomainRetailMediaAdFormat
import com.intermarche.moninter.data.retailmedia.s2s.network.toSearchAdsRequestJson
import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.retailmedia.Quadriptique
import com.intermarche.moninter.domain.retailmedia.RetailMediaAdFormat
import com.intermarche.moninter.domain.retailmedia.RetailMediaRequest
import com.intermarche.moninter.domain.retailmedia.s2s.RetailMediaAdsRepository
import kotlinx.coroutines.rx2.await

class RetailMediaAdsRepositoryImpl(
    private val api: RetailMediaAdsApi,
    private val uniqueIdGenerator: UniqueIdGenerator,
    private val scoreLevelsRepository: ScoreLevelsRepository,
) : RetailMediaAdsRepository {
    override suspend fun fetchAdsQuadriptiqueHome(
        storeId: String,
        retailMediaRequest: RetailMediaRequest,
    ): Result<Quadriptique?> {
        return executeSafeApiCall {
            val idfa = uniqueIdGenerator.getUserAdvertisingIdOrEmpty()
            val request = retailMediaRequest.toSearchAdsRequestJson(idfa)
            api.fetchRetailMediaAds(
                storeId = storeId,
                body = request,
            )
        }.mapCatching {
            val scoreLevels =
                scoreLevelsRepository.getScoreLevels().onErrorReturnItem(emptyList()).await()
            it.toDomainQuadriptique(scoreLevels)
        }
    }

    override suspend fun fetchAds(
        storeId: String,
        retailMediaRequest: List<RetailMediaRequest>,
    ): Result<List<RetailMediaAdFormat>> {
        return executeSafeApiCall {
            val idfa = uniqueIdGenerator.getUserAdvertisingIdOrEmpty()
            val request = retailMediaRequest.toSearchAdsRequestJson(idfa)
            api.fetchRetailMediaAds(
                storeId = storeId,
                body = request,
            )
        }.mapCatching {
            val scoreLevels =
                scoreLevelsRepository.getScoreLevels().onErrorReturnItem(emptyList()).await()
            it.toDomainRetailMediaAdFormat(scoreLevels = scoreLevels)
        }
    }

    override suspend fun sendOrderTag(
        isDebug: Boolean,
        orderId: String,
        orderAmount: Double,
        items: List<Item>,
    ): Result<Unit> {
        // implementation will be added with  SHOP-4586
        return Result.success(Unit)
    }

    override suspend fun sendUrlsTag(urls: List<String?>): Result<Unit> {
        // implementation will be added with  SHOP-4586
        return Result.success(Unit)
    }
}
