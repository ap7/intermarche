package com.intermarche.moninter.data.network.gasstation

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.domain.gasstation.GasPricesForStation
import com.intermarche.moninter.domain.gasstation.GasStationDetails
import com.intermarche.moninter.domain.gasstation.GasStationRepository

private const val CACHE_KEY_PREFIX = "GAS_PRICES_KEY_"

class GasStationRepositoryImp(
    private val gasStationApi: GasStationApi,
    private val cache: Cache<GasPricesForStation>,
) : GasStationRepository {
    override suspend fun getPrices(storeId: String): Result<GasPricesForStation> {
        val cacheKey = "$CACHE_KEY_PREFIX$storeId"
        return cache.get(cacheKey)?.let {
            Result.success(it)
        } ?: executeSafeApiCall {
            gasStationApi.getPrices(storeId)
        }.map {
            val data = it.toDomain()
            cache.put(cacheKey, data)
            data
        }
    }

    override suspend fun getGasStationDetail(storeId: String): Result<GasStationDetails> {
        return executeSafeApiCall { gasStationApi.gasStationInfos(storeId) }.map { it.toDomain() }
    }
}
