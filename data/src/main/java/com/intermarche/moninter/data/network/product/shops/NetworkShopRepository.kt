package com.intermarche.moninter.data.network.product.shops

import com.intermarche.moninter.data.network.product.search.ProductSearchApi
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.shop.HomeShops
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.domain.store.shop.ShopRepository
import io.reactivex.Single


class NetworkShopRepository(private val productApi: ProductSearchApi) : ShopRepository {
    override fun getHomeShops(storeId: String): Single<HomeShops> {
        return productApi.shopsLight(storeId).map { it.toHomeShops() }
    }

    override fun getShop(storeId: String, shopId: String, imageUrl: String?): Single<Shop> {
        return productApi.shop(storeId = storeId, shopId = shopId).map { it.toShop(imageUrl) }
    }

    override fun getProductsByCategory(storeId: String, query: Query): Single<ProductList> {
        return productApi.shopProductsByCategory(storeId = storeId,
                                                 shopId = query.shopCategory!!.shopId,
                                                 categoryId = query.shopCategory!!.categoryId,
                                                 pageIndex = query.pageIndex,
                                                 pageSize = query.pageSize)
                .map { it.toProductList() }
    }
}
