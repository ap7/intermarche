package com.intermarche.moninter.data.network.product.shops

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.product.search.ProductSearchApi
import com.intermarche.moninter.data.network.product.search.toJson
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.domain.store.shop.GetGalleryInteractor.GalleryType.HOME
import com.intermarche.moninter.domain.store.shop.GetGalleryInteractor.GalleryType.PROMOTIONS
import com.intermarche.moninter.domain.store.shop.HomeGalleries
import com.intermarche.moninter.domain.store.shop.HomeShops
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.domain.store.shop.ShopRepository
import io.reactivex.Single

class NetworkShopRepository(
    private val productApi: ProductSearchApi,
    private val homeShopsCache: Cache<HomeShops>,
    private val shopCache: Cache<Shop>,
    private val galleryCache: Cache<Gallery>,
    private val scoreLevelsRepository: ScoreLevelsRepository,
) : ShopRepository {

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
                (
                    homeShopsCache.get(storeId)
                        ?: HomeShops(emptyList())
                    ).apply { failedToRefresh = true }
            }
    }

    override fun getShop(
        storeId: String,
        shopId: String,
        imageUrl: String?,
        forceLoad: Boolean,
        catalogType: List<CatalogType>,
    ): Single<Shop> {
        val cacheKey = "$storeId:$shopId"

        if (!forceLoad) {
            shopCache.get(cacheKey)?.let {
                return Single.just(it)
            }
        }
        return scoreLevelsRepository.getScoreLevels().flatMap { scoreLevels ->
            productApi.shop(
                storeId = storeId,
                shopId = shopId,
                body = Query(catalogType = catalogType).toJson(),
            )
                .map { it.toShop(imageUrl, scoreLevels = scoreLevels) }
                .doOnSuccess { shopCache.put(cacheKey, it) }
        }
    }

    override fun getProductByQuery(
        storeId: String,
        query: Query,
        withCache: Boolean,
    ): Single<ProductList> {
        return scoreLevelsRepository.getScoreLevels()
            .flatMap { scoreLevels ->
                productApi.shopProductsByCategory(
                    storeId = storeId,
                    shopId = query.shopCategory!!.shopId,
                    categoryId = query.shopCategory!!.categoryId,
                    body = query.toJson(),
                )
                    .map { category ->
                        // Si un/des filtre/s brand est/sont selectionné/s on ne prend pour total que la somme des productcounts du/des filtre/s selectionné/s
                        if (query.filters.isNotEmpty() && query.filters.any { filter -> filter.type.toJson() == FILTER_TYPE_BRAND }) {
                            category.toProductList(
                                newTotalCountProduct = category.filters?.filter { filter ->
                                    filter.type == FILTER_TYPE_BRAND && query.filters.map { it.toJson() }
                                        .any { it.isEqualsTo(filter) }
                                }?.sumOf { filter -> filter.productCount }
                                    ?: 0,
                                currentPage = query.pageIndex,
                                scoreLevels = scoreLevels,
                            )
                        } else {
                            // Compute total count of product based on total of each filter product count in type "BRAND" (type ==1)
                            category.toProductList(
                                newTotalCountProduct = category.filters?.filter { filter -> filter.type == FILTER_TYPE_BRAND }
                                    ?.sumOf { filter -> filter.productCount }
                                    ?: 0,
                                currentPage = query.pageIndex,
                                scoreLevels = scoreLevels,
                            )
                        }
                    }
            }
    }

    override fun getShopGallery(
        storeId: String,
        galleryType: String,
        forceLoad: Boolean,
    ): Single<Gallery> {
        val cacheName = "$storeId$galleryType"
        val cache = if (forceLoad) null else galleryCache.get(cacheName)

        return if (cache != null) {
            Single.just(cache)
        } else {
            productApi.shopGallery(storeId, galleryType)
                .map { it.toGallery() }
                .doOnSuccess { galleryCache.put(cacheName, it) }
                .onErrorResumeNext { t ->
                    galleryCache.get(cacheName)?.let { cache -> Single.just(cache) }
                        ?: Single.error(t)
                }
        }
    }

    override fun getShopGalleries(storeId: String, forceLoad: Boolean): Single<HomeGalleries> {
        val cachePromoName = "$storeId${PROMOTIONS.name}"
        val cacheHomeName = "$storeId${HOME.name}"
        val cache = if (forceLoad) {
            null
        } else {
            val promoCache = galleryCache.get(cachePromoName)
            val homeCache = galleryCache.get(cacheHomeName)
            if (promoCache == null || homeCache == null) {
                null
            } else {
                HomeGalleries(
                    promoGallery = promoCache,
                    homeGallery = homeCache,
                )
            }
        }

        return if (cache != null) {
            Single.just(cache)
        } else {
            productApi.shopGalleries(storeId)
                .map { it.toGalleries() }
                .doOnSuccess {
                    it.promoGallery?.let { galleryCache.put(cachePromoName, it) }
                        ?: galleryCache.drop(cachePromoName)
                    it.homeGallery?.let { galleryCache.put(cacheHomeName, it) }
                        ?: galleryCache.drop(cacheHomeName)
                }
                .onErrorResumeNext { t ->
                    val promoCache = galleryCache.get(cachePromoName)
                    val homeCache = galleryCache.get(cacheHomeName)
                    if (promoCache == null && homeCache == null) {
                        Single.error(t)
                    } else {
                        Single.just(
                            HomeGalleries(
                                promoGallery = promoCache,
                                homeGallery = homeCache,
                            ),
                        )
                    }
                }
        }
    }
}

const val FILTER_TYPE_BRAND = 1
