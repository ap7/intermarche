package com.intermarche.moninter.domain.product.category

import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult.NoEcommerceStoreResult
import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult.StoreStatusExceptionResult
import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult.SuccessResult
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.domain.store.shop.HomeGalleries
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.safeGet
import io.reactivex.Observable
import timber.log.Timber

class GetUniversesUseCase(
    private val categoryRepository: ProductCategoryRepository,
    private val shopRepository: ShopRepository,
    private val storesManager: UserStoresManager,
) {
    fun execute(
        forceLoad: Boolean = false,
    ): Observable<GetUniversesUseCaseResult> {
        return storesManager.observeStoreStatus()
            .distinctUntilChanged()
            .flatMap { storeStatus ->
                if (storeStatus is StorePresent) {
                    val store = storeStatus.store
                    if (!store.eCommerceIsAvailable()) {
                        Observable.just(NoEcommerceStoreResult)
                    } else {
                        observeShopGalleries(store, forceLoad)
                            .flatMap { promotionShop ->
                                if (forceLoad) {
                                    categoryRepository.refresh(storeId = store.id, forceLoad)
                                        .toSingleDefault(true)
                                        .flatMapObservable {
                                            Observable.just(Pair(promotionShop, false))
                                        }
                                        .onErrorReturn { t: Throwable ->
                                            Timber.e("onErrorResumeNext $t")
                                            Pair(promotionShop, true)
                                        }
                                } else {
                                    Observable.just(Pair(promotionShop, false))
                                }
                            }.switchMap { (promotionShop, refreshFail) ->
                                observeUniverses(store)
                                    .map {
                                        SuccessResult(promotionShop.safeGet(), it, refreshFail)
                                    }
                            }.onErrorReturn { t: Throwable ->
                                SuccessResult(null, emptyList(), false)
                            }
                    }
                } else {
                    Observable.just(
                        StoreStatusExceptionResult(
                            storeStatusException = StoreStatusException(
                                storeStatus
                            )
                        )
                    )
                }
            }
    }

    private fun observeShopGalleries(
        store: Store,
        forceLoad: Boolean
    ): Observable<Optional<Gallery>> {
        return shopRepository.getShopGalleries(storeId = store.id, forceLoad)
            .toObservable()
            .onErrorReturn {
                return@onErrorReturn HomeGalleries(null, null)
            }
            .map {
                val promoGalleries = it.promoGallery
                if (promoGalleries != null) Optional(promoGalleries) else empty()
            }
    }

    private fun observeUniverses(store: Store): Observable<List<ProductCategory>> {
        return categoryRepository.observeUniverses()
            .switchMap { categories ->
                val filterPromoShop = categories.filterNot {
                    it.shopId == PROMO_SHOP_ID
                }
                if (filterPromoShop.isEmpty()) {
                    // No root categories, we try to download catalog
                    // If it fails, we display an empty list
                    categoryRepository.refresh(storeId = store.id, true)
                        .andThen(Observable.empty<List<ProductCategory>>())
                        .onErrorReturn { emptyList() }
                } else {
                    Observable.just(filterPromoShop)
                }
            }
    }
}

sealed class GetUniversesUseCaseResult {
    object NoEcommerceStoreResult : GetUniversesUseCaseResult()
    data class StoreStatusExceptionResult(val storeStatusException: StoreStatusException) :
        GetUniversesUseCaseResult()

    data class SuccessResult(
        val promotionShop: Gallery?,
        val productCategories: List<ProductCategory>,
        val failedToLoad: Boolean
    ) : GetUniversesUseCaseResult()
}
