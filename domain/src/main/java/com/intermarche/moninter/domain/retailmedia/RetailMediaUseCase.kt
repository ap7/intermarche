package com.intermarche.moninter.domain.retailmedia

import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.safeGet
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.rx2.await
import kotlinx.coroutines.withContext
import timber.log.Timber

class RetailMediaUseCase(
    private val repository: RetailMediaRepository,
    private val productSearchRepository: ProductSearchRepository,
    private val storesManager: UserStoresManager,
    private val shopRepository: ShopRepository,
    private val uniqueIdGenerator: UniqueIdGenerator,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    companion object {
        const val MIN_PRODUCT_AVAILABLE_IN_SHOP = 3
    }

    suspend fun fetchAdsQuadriptiqueHome(
        retailMediaRequest: RetailMediaRequest,
        storeId: String
    ): Quadriptique? {
        return withContext(backgroundDispatcher) {
            val result = repository.fetchAds(retailMediaRequest).await()
            result.safeGet()
                ?.takeIf {
                    it.retailMediaPlacement.template == TEMPLATE_RETAIL_MEDIA.QUADRIPTIQUE &&
                        !it.brandImageUrl.isNullOrBlank()
                }
                ?.let { retailMediaAd ->
                    Timber.e(retailMediaAd.toString())
                    val shouldShowRedirectionJob = async {
                        shouldShowShopRedirection(
                            storeId,
                            shopId = retailMediaAd.retailMediaPlacement.callToAction?.shopId
                        ).await()
                    }

                    val listProduct = async(backgroundDispatcher) {
                        fetchProductListFromAds(retailMediaAd.retailMediaPlacement, storeId).await()
                    }.await()

                    val shouldShowRedirection = shouldShowRedirectionJob.await()
                    listProduct.distinct().toList().takeIf { it.isNotEmpty() }?.let {
                        Quadriptique(
                            retailMediaAd,
                            it,
                            retailMediaAd.retailMediaPlacement.callToAction?.shopId,
                            shouldShowRedirection
                        )
                    }
                }
        }
    }

    private fun fetchProductListFromAds(
        retailMediaPlacement: RetailMediaPlacement,
        storeId: String
    ): Single<List<Product>> {
        return Single.fromCallable {
            retailMediaPlacement.productsRetailMedia.map { it.productIds }
                .distinct().flatten()
        }.flatMap {
            productSearchRepository.getProductsDetails(
                storeId,
                it
            )
        }.flatMapObservable {
            Observable.fromIterable(it)
        }.map {
            it.product
        }.filter {
            it.isAvailable
        }.toList().flatMap { listProduct ->
            val productQuadriptique = mutableListOf<Product>()
            val listsOfIds =
                retailMediaPlacement.productsRetailMedia.map { it.productIds }
            for (list in listsOfIds) {
                listProduct.firstOrNull { it.idProduit in list }?.let {
                    productQuadriptique.add(it)
                }
            }
            return@flatMap Single.just(productQuadriptique.toList())
        }.onErrorReturnItem(emptyList())
    }

    fun fetchAds(retailMediaRequest: List<RetailMediaRequest>): Observable<Optional<RetailMediaAdFormat>> {
        return Observable.fromIterable(retailMediaRequest)
            .concatMap { request ->
                repository.fetchAds(request).filter {
                    it.isPresent
                }.map {
                    it.get()
                }.toObservable()
            }
            .flatMap { retailMediaAd ->
                when (retailMediaAd.retailMediaPlacement.template) {
                    TEMPLATE_RETAIL_MEDIA.DIPTIQUE -> storesManager.getStoreOrError()
                        .flatMap { store ->
                            productSearchRepository.getProductsDetails(
                                store.id,
                                retailMediaAd.retailMediaPlacement.productsRetailMedia.map { it.productIds }
                                    .flatten()
                            )
                                .map { list ->
                                    list.first { it.product.isAvailable }.product
                                }.zipWith(
                                    shouldShowShopRedirection(
                                        store.id,
                                        shopId = retailMediaAd.retailMediaPlacement.callToAction?.shopId
                                    )
                                ) { product: Product, shouldShowShopRedirection ->
                                    Optional(
                                        Dyptique(
                                            retailMediaAd,
                                            product,
                                            shouldShowShopRedirection
                                        )
                                    )
                                }
                        }.toObservable()
                    TEMPLATE_RETAIL_MEDIA.DISPLAY -> {
                        return@flatMap Observable.just(
                            if (retailMediaAd.bannerImageUrl == null ||
                                retailMediaAd.retailMediaPlacement.callToAction == null
                            )
                                empty()
                            else Optional(
                                DisplayFormat(
                                    retailMediaAd = retailMediaAd
                                )
                            )
                        )
                    }
                    else -> Observable.just(empty())
                }
            }
    }

    private fun shouldShowShopRedirection(storeId: String, shopId: String?): Single<Boolean> {
        return shopId?.let {
            shopRepository.getShop(
                storeId = storeId,
                shopId = it,
                imageUrl = null,
                forceLoad = false
            )
                .map { shop ->
                    shop.defaultCategoryProducts.filter { it.isAvailable }
                        .count() >= MIN_PRODUCT_AVAILABLE_IN_SHOP
                }
                .onErrorReturn {
                    false
                }
        } ?: Single.just(false)
    }

    fun sendOrderTag(
        isDebug: Boolean,
        orderId: String,
        orderAmount: Double,
        items: List<ShoppingCart.Item>
    ): Completable {
        return uniqueIdGenerator.observeAdvertisingInfo()
            .flatMapCompletable {
                repository.sendOrderTag(isDebug, orderId, orderAmount, items, it)
            }
    }

    fun sendUrlsTag(url: List<String?>): Completable {
        return Observable.fromIterable(url.filterNot { it.isNullOrBlank() })
            .flatMapCompletable {
                uniqueIdGenerator.observeAdvertisingInfo()
                    .onErrorReturn {
                        Timber.e(it.toString())
                        ""
                    }
                    .flatMapCompletable { userId ->
                        repository.sendUrlTag(it, userId)
                    }
            }
    }
}

data class RetailMediaRequest(
    val firstCategoryId: String? = null,
    val secondCategoryId: String? = null,
    val thirdCategoryId: String? = null,
    val filterId: String? = null,
    val searchKeyword: String? = null,
    val userAgent: String? = null,
    val placementID: Int
)
