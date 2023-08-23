package com.intermarche.moninter.data.network.shopAnimations

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationsRepository
import io.reactivex.Single

class ShopAnimationsNetworkRepository(
    private val shopApi: ShopAnimationsApi,
    private val homeShopAnimationCache: Cache<Array<ShopAnimation>>,
) : ShopAnimationsRepository {

    companion object {
        const val HOME_ANIMATIONS_CACHE_KEY = "HOME_ANIMATIONS_CACHE_KEY"
    }

    override fun getHomeShopAnimations(
        idStore: String,
        forceLoad: Boolean,
    ): Single<List<ShopAnimation>> {
        val homeShopAnimationsFromCache =
            if (forceLoad) null else homeShopAnimationCache.get(HOME_ANIMATIONS_CACHE_KEY)

        return if (homeShopAnimationsFromCache != null) {
            Single.just(
                homeShopAnimationsFromCache.toList(),
            )
        } else {
            shopApi.getHomeShopAnimations(idStore)
                .map { it.toShopAnimationsList() }
                .doOnSuccess {
                    homeShopAnimationCache.put(
                        HOME_ANIMATIONS_CACHE_KEY,
                        it.toTypedArray(),
                    )
                }
                .onErrorReturn {
                    homeShopAnimationCache.get(HOME_ANIMATIONS_CACHE_KEY).orEmpty().toList()
                }
        }
    }

    override fun getOrderRecapAnimations(orderId: String): Single<List<ShopAnimation>> =
        shopApi.getOrderRecapAnimations(orderId).map { it.toShopAnimationsList() }
}
