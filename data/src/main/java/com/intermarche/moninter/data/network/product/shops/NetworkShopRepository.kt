package com.intermarche.moninter.data.network.product.shops

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.product.search.ProductSearchApi
import com.intermarche.moninter.data.network.product.search.ProductSearchRequestJson
import com.intermarche.moninter.data.network.product.search.toFilter
import com.intermarche.moninter.data.network.product.search.toJson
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
                .onErrorReturn {
                    (homeShopsCache.get(storeId) ?: HomeShops(emptyList())).apply { failedToRefresh = true }
                }
    }

    override fun getShop(storeId: String, shopId: String, imageUrl: String?, forceLoad: Boolean): Single<Shop> {
        val cacheKey = "$storeId:$shopId"

        if (!forceLoad) {
            shopCache.get(cacheKey)?.let {
                return Single.just(it)
            }
        }

        return productApi.shop(storeId = storeId,
                               shopId = shopId,
                               body = Query().toJson())
                .map { it.toShop(imageUrl) }
                .doOnSuccess { shopCache.put(cacheKey, it) }
    }

    override fun getProductsByCategory(storeId: String, query: Query): Single<ProductList> {
        return productApi.shopProductsByCategory(storeId = storeId,
                                                 shopId = query.shopCategory!!.shopId,
                                                 categoryId = query.shopCategory!!.categoryId,
                                                 body = query.toJson())
                .map { category ->
                    val totalCount =
                            if (query.filters.isNotEmpty())
                                // TODO ce calcul est foireux
                                category.filters.filter { query.filters.map { filter -> filter.toJson() }.contains(it) }.groupBy { filter -> filter.type }.values.first().sumBy { filter -> filter.productCount }

                            else // Compute total count of product based on total of each filter product count in type "BRAND" (type ==1)
                                category.filters.filter { filter -> filter.type == FILTER_TYPE_BRAND }.sumBy { filter -> filter.productCount }

                    category.toProductList(totalCount, query.pageIndex)
                }
    }
}

private const val FILTER_TYPE_BRAND = 1
