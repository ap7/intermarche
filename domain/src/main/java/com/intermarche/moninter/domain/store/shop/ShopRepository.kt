package com.intermarche.moninter.domain.store.shop

import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import io.reactivex.Single


interface ShopRepository {

    fun getHomeShops(storeId: String, forceLoad: Boolean = false): Single<HomeShops>
    fun getShop(storeId: String, shopId: String, imageUrl: String?, forceLoad: Boolean = false): Single<Shop>
    fun getProductsByCategory(storeId: String, lastTotalCountProduct: Int, query: Query): Single<ProductList>

}
