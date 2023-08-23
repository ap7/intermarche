package com.intermarche.moninter.domain.store.shop

import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.defaultCatalogType
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import io.reactivex.Single

interface ShopRepository : BaseProductListRepository {

    fun getHomeShops(storeId: String, forceLoad: Boolean = false): Single<HomeShops>
    fun getShop(
        storeId: String,
        shopId: String,
        imageUrl: String? = null,
        forceLoad: Boolean = false,
        catalogType: List<CatalogType> = defaultCatalogType,
    ): Single<Shop>

    fun getShopGallery(
        storeId: String,
        galleryType: String,
        forceLoad: Boolean = false,
    ): Single<Gallery>

    fun getShopGalleries(storeId: String, forceLoad: Boolean = false): Single<HomeGalleries>
}

interface BaseProductListRepository {
    fun getProductByQuery(
        storeId: String,
        query: Query,
        withCache: Boolean = true,
    ): Single<ProductList>
}
