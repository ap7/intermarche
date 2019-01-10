package com.intermarche.moninter.domain.store.shop

import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import io.reactivex.Single


interface ShopRepository {

    fun getHomeShops(storeId: String, forceLoad: Boolean = false): Single<HomeShops>
    fun getShop(storeId: String, shopId: String, imageUrl: String?, forceLoad: Boolean = false): Single<Shop>
    fun getProductsByCategory(storeId: String, query: Query): Single<ProductList>

    fun getShopGallery(storeId: String, galleryType: String, forceLoad: Boolean = false): Single<Gallery>
    fun getShopGalleries(storeId: String, forceLoad: Boolean = false): Single<HomeGalleries>

}
