package com.intermarche.moninter.data.network.loyalty

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.domain.stickers.StickersOperation
import com.intermarche.moninter.domain.stickers.StickersOperationsRepository
import io.reactivex.Single

class NetworkStickersOperationsRepository(
    private val loyaltyApi: LoyaltyApi,
    private val cache: Cache<List<StickersOperation>>
) : StickersOperationsRepository {

    companion object {
        private const val CACHE_KEY = "STICKERS_OPERATIONS"
    }

    override fun getOperations(): Single<List<StickersOperation>> {
        cache.get(CACHE_KEY)?.let {
            return Single.just(it)
        }

        return loyaltyApi.getStickers()
            .map {
                val data = it.toDomain()
                cache.put(CACHE_KEY, data)
                data
            }
    }
}
