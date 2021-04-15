package com.intermarche.moninter.data.network.gasstation

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.domain.gasstation.GasPrice
import com.intermarche.moninter.domain.gasstation.GasStationRepository
import io.reactivex.Single


private const val CACHE_KEY_PREFIX = "GAS_PRICES_"

class GasStationRepositoryImp(
        private val gasStationApi: GasStationApi,
        private val cache: Cache<List<GasPrice>>
): GasStationRepository {
    override fun getPrices(storeId: String): Single<List<GasPrice>> {
        val cacheKey = "$CACHE_KEY_PREFIX$storeId"

        cache.get(cacheKey)?.let {
            return Single.just(it)
        }

        return gasStationApi.getPrices(storeId).map {
            val data = it.toDomain()
            cache.put(cacheKey, data)
            data
        }
    }
}
