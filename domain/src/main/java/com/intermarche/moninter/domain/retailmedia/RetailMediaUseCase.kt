package com.intermarche.moninter.domain.retailmedia

import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import timber.log.Timber

class RetailMediaUseCase(
    private val repository: RetailMediaRepository,
    private val productSearchRepository: ProductSearchRepository,
    private val storesManager: UserStoresManager,
    private val shopRepository: ShopRepository,
    private val uniqueIdGenerator: UniqueIdGenerator
) {
    companion object {
        const val MIN_PRODUCT_AVAILABLE_IN_SHOP = 3
    }

    fun fetchDyptique(retailMediaRequest: RetailMediaRequest): Single<Dyptique> {
        return repository.fetchAds(retailMediaRequest)
            .flatMap { retailMedia ->
                storesManager.getStoreOrError()
                    .flatMap { store ->
                        productSearchRepository.getProductsDetails(
                            store.id,
                            retailMedia.retailMediaPlacement.productsRetailMedia.map { it.productIds }
                                .flatten().map { it.toString() }
                        )
                            .map { list ->
                                list.first { it.product.isAvailable }.product
                            }.zipWith(
                                shouldShowShopRedirection(
                                    store.id,
                                    shopId = retailMedia.retailMediaPlacement.callToAction?.shopId
                                ),
                                { product: Product, shouldShowShopRedirection ->
                                    Dyptique(retailMedia, product, shouldShowShopRedirection)
                                }
                            )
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
    val userAgent: String? = null
)
