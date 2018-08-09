package com.intermarche.moninter.data.network.product.shops

import android.support.annotation.VisibleForTesting
import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.product.search.ProductSearchApi
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.shop.HomeShops
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import io.reactivex.Single
import org.threeten.bp.Instant
import org.threeten.bp.ZonedDateTime


class NetworkShopRepository(private val productApi: ProductSearchApi,
                            private val homeShopsCache: Cache<HomeShops>,
                            private val shopCache: Cache<Shop>) : ShopRepository {

    override fun getHomeShops(storeId: String, forceLoad: Boolean): Single<HomeShops> {
        if (!forceLoad) {
            homeShopsCache.get(storeId)?.let {
                return Single.just(it)
            }
        }

        return productApi.shopsLight(storeId)
                .map { it.toHomeShops() }
                .doOnSuccess { homeShopsCache.put(storeId, it, untilTomorrow()) }
    }

    override fun getShop(storeId: String, shopId: String, imageUrl: String?, forceLoad: Boolean): Single<Shop> {
        val cacheKey = "$storeId:$shopId"

        if (!forceLoad) {
            shopCache.get(cacheKey)?.let {
                return Single.just(it)
            }
        }

        return productApi.shop(storeId = storeId, shopId = shopId)
                .map { it.toShop(imageUrl) }
                .doOnSuccess { shopCache.put(cacheKey, it, untilTomorrow()) }
    }

    override fun getProductsByCategory(storeId: String, query: Query): Single<ProductList> {
        return productApi.shopProductsByCategory(storeId = storeId,
                                                 shopId = query.shopCategory!!.shopId,
                                                 categoryId = query.shopCategory!!.categoryId,
                                                 pageIndex = query.pageIndex,
                                                 pageSize = query.pageSize)
                .map { it.toProductList() }
    }

    @VisibleForTesting fun untilTomorrow(): Instant = ZonedDateTime.now(ZONE_ID_PARIS)
            .plusDays(1)
            .withHour(0)
            .withMinute(0)
            .withSecond(0)
            .withNano(0)
            .toInstant()

}
