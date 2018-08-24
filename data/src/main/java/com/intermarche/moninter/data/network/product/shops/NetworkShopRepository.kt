package com.intermarche.moninter.data.network.product.shops

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.product.search.ProductSearchApi
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.shop.HomeShops
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.domain.store.shop.ShopRepository
import io.reactivex.Single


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
                .doOnSuccess { homeShopsCache.put(storeId, it) }
                .onErrorReturn { (homeShopsCache.get(storeId) ?: HomeShops(emptyList())).apply { failedToRefresh = true } }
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
                .doOnSuccess { shopCache.put(cacheKey, it) }
    }

    override fun getProductsByCategory(storeId: String, lastTotalCountProduct: Int, query: Query): Single<ProductList> {
        return productApi.shopProductsByCategory(storeId = storeId,
                                                 shopId = query.shopCategory!!.shopId,
                                                 categoryId = query.shopCategory!!.categoryId,
                                                 pageIndex = query.pageIndex,
                                                 pageSize = query.pageSize)
                .map {
                    //Pagination inside app (The WS do not return the number of total products)
                    var newTotalCountProduct: Int
                    when {
                        (lastTotalCountProduct == 0 && it.products.size >= query.pageSize) -> newTotalCountProduct = it.products.size + 1
                        (lastTotalCountProduct == 0 && it.products.size < query.pageSize) -> newTotalCountProduct = it.products.size
                        (lastTotalCountProduct > 0 && it.products.size >= query.pageSize) -> newTotalCountProduct = lastTotalCountProduct + it.products.size
                        (lastTotalCountProduct > 0 && it.products.size < query.pageSize) -> newTotalCountProduct = lastTotalCountProduct + it.products.size - 1
                        else -> newTotalCountProduct = it.products.size
                    }

                    it.toProductList(newTotalCountProduct, query.pageIndex)
                }
    }


}
