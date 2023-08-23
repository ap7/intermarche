package com.intermarche.moninter.domain.retailmedia

import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.retailmedia.TemplateRetailMediaFormat.MARRONNIERS
import com.intermarche.moninter.domain.retailmedia.TemplateRetailMediaFormat.QUADRIPTIQUE
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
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
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    companion object {
        const val MIN_PRODUCT_AVAILABLE_IN_SHOP = 3
        const val MAX_NUMBER_OF_PRODUCTS_IN_DIPTYQUE_V_2 = 6
    }

    suspend fun fetchAdsQuadriptiqueHome(
        retailMediaRequest: RetailMediaRequest,
        storeId: String,
    ): Quadriptique? {
        return withContext(backgroundDispatcher) {
            kotlin.runCatching {
                val result = repository.fetchAds(listOf(retailMediaRequest)).await().firstOrNull()
                result?.takeIf {
                    it.template == QUADRIPTIQUE &&
                        !it.brandImageUrl.isNullOrBlank()
                }
                    ?.let { retailMediaAd ->
                        Timber.e(retailMediaAd.toString())
                        val shouldShowRedirectionJob = async {
                            shouldShowShopRedirection(
                                storeId,
                                shopId = retailMediaAd.callToAction?.shopId,
                            ).await()
                        }

                        val listProduct = withContext(backgroundDispatcher) {
                            fetchProductListFromAds(
                                retailMediaAd,
                                storeId,
                            ).onErrorReturnItem(emptyList()).await()
                        }

                        val shouldShowRedirection = shouldShowRedirectionJob.await()
                        listProduct.distinct().toList().takeIf { it.isNotEmpty() }?.let {
                            Quadriptique(
                                retailMediaAd,
                                it,
                                retailMediaAd.callToAction?.shopId,
                                shouldShowRedirection,
                            )
                        }
                    }
            }.getOrNull()
        }
    }

    private fun fetchProductListFromAds(
        retailMediaAd: RetailMediaAd,
        storeId: String,
    ): Single<List<Product>> {
        return Single.fromCallable {
            retailMediaAd.productsRetailMedia.map { it.productIds }
                .flatten().distinct()
        }.flatMap {
            productSearchRepository.getProductsByEans(
                storeId,
                it,
            )
        }.map { list ->
            list.filter {
                it.isAvailable
            }
        }.map { listProduct ->
            val productVariant = mutableListOf<Product>()
            val addedProduct = mutableListOf<String>()
            val listsOfIds = retailMediaAd.productsRetailMedia.map { productRetailMedia ->
                productRetailMedia.productIds
            }
            for (list in listsOfIds) {
                listProduct.firstOrNull { (it.idProduit in list) && (it.idProduit !in addedProduct) }
                    ?.let {
                        addedProduct.add(it.idProduit)
                        productVariant.add(it)
                    }
            }
            productVariant.map { it.copy(isSponsored = true) }.toList()
        }.onErrorReturnItem(emptyList())
    }

    @Suppress("LongMethod")
    fun fetchAds(retailMediaRequest: List<RetailMediaRequest>): Observable<RetailMediaAdFormat> {
        return repository.fetchAds(retailMediaRequest).flatMapObservable {
            Observable.fromIterable(it)
        }.flatMap { retailMediaAd ->
            when (retailMediaAd.template) {
                TemplateRetailMediaFormat.DIPTYQUEV2 -> {
                    if (retailMediaAd.brandImageUrl == null) {
                        Observable.just(empty())
                    } else {
                        storesManager.getStoreOrError()
                            .flatMap { store ->
                                fetchProductListFromAds(retailMediaAd, store.id)
                            }
                            .map {
                                if (it.isEmpty()) {
                                    Timber.e("no product found in Diptyque v2")
                                    empty()
                                } else {
                                    Optional(
                                        DiptyqueV2(
                                            retailMediaAd,
                                            it.take(MAX_NUMBER_OF_PRODUCTS_IN_DIPTYQUE_V_2),
                                        ),
                                    )
                                }
                            }.onErrorReturn { empty() }.toObservable()
                    }
                }
                TemplateRetailMediaFormat.DIPTIQUEV1 -> storesManager.getStoreOrError()
                    .flatMap { store ->
                        productSearchRepository.getProductsByEans(
                            store.id,
                            retailMediaAd.productsRetailMedia.map { it.productIds }
                                .flatten().distinct(),
                        )
                            .map { list ->
                                list.first { it.isAvailable }
                            }.zipWith(
                                shouldShowShopRedirection(
                                    store.id,
                                    shopId = retailMediaAd.callToAction?.shopId,
                                ),
                            ) { product: Product, shouldShowShopRedirection ->
                                Optional(
                                    DiptyqueV1(
                                        retailMediaAd,
                                        product,
                                        shouldShowShopRedirection,
                                    ),
                                )
                            }
                    }.onErrorReturn { empty() }.toObservable()
                TemplateRetailMediaFormat.DISPLAY -> {
                    return@flatMap Observable.just(
                        if (retailMediaAd.bannerImageUrl == null ||
                            retailMediaAd.callToAction == null
                        ) {
                            empty()
                        } else {
                            Optional(
                                DisplayFormat(
                                    retailMediaAd = retailMediaAd,
                                ),
                            )
                        },
                    )
                }
                QUADRIPTIQUE -> Observable.just(empty())
                MARRONNIERS -> if (retailMediaAd.brandImageUrl.isNullOrBlank()) {
                    Observable.just(empty())
                } else {
                    storesManager.getStoreOrError()
                        .flatMap { store ->
                            fetchProductListFromAds(retailMediaAd, store.id)
                        }
                        .map { productList ->
                            productList.distinct().takeUnless {
                                it.size < MIN_PRODUCT_AVAILABLE_IN_SHOP
                            }?.let {
                                Optional(
                                    Marronniers(
                                        retailMediaAd,
                                        it,
                                    ),
                                )
                            } ?: empty()
                        }.onErrorReturn { empty() }.toObservable()
                }
            }
        }.filter {
            it.isPresent
        }.map {
            it.get()
        }
    }

    private fun shouldShowShopRedirection(storeId: String, shopId: String?): Single<Boolean> {
        return shopId?.let { idShop ->
            shopRepository.getShop(
                storeId = storeId,
                shopId = idShop,
                imageUrl = null,
                forceLoad = false,
            )
                .map { shop ->
                    shop.defaultCategoryProducts.count { it.isAvailable } >= MIN_PRODUCT_AVAILABLE_IN_SHOP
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
        items: List<ShoppingCart.Item>,
    ): Completable {
        return uniqueIdGenerator.getAdvertisingId()
            .flatMapCompletable {
                repository.sendOrderTag(isDebug, orderId, orderAmount, items, it)
            }
    }

    fun sendUrlsTag(url: List<String?>): Completable {
        return Observable.fromIterable(url.filterNot { it.isNullOrBlank() })
            .flatMapCompletable {
                repository.sendUrlTag(it)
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
    val placementID: Int,
)
