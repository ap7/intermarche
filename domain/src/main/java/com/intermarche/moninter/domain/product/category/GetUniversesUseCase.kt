package com.intermarche.moninter.domain.product.category

import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult.NoEcommerceStoreResult
import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult.StoreStatusExceptionResult
import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult.SuccessResult
import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.domain.store.shop.HomeGalleries
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.store.user.toStoreOrException
import io.reactivex.Observable
import io.reactivex.Single
import timber.log.Timber

class GetUniversesUseCase(
        private val categoryRepository: ProductCategoryRepository,
        private val shopRepository: ShopRepository,
        private val storesManager: UserStoresManager,
) {

    fun execute(forceLoad: Boolean = false, onSuccessHomeGalleries: ((HomeGalleries) -> Unit)? = null, onFailureHomeGalleries: ((Throwable) -> Unit)? = null): Observable<GetUniversesUseCaseResult> {
        return storesManager.observeStoreStatus()
                .distinctUntilChanged()
                .flatMap {
                    if (it is StorePresent) {
                        val store = it.store
                        if (!store.eCommerceIsAvailable()) {
                            Observable.just(NoEcommerceStoreResult)
                        } else {
                            shopRepository.getShopGalleries(storeId = store.id, forceLoad)
                                    .toObservable()
                                    .onErrorReturn {
                                        Timber.e("getShopGalleries${it.toString()}")
                                        onFailureHomeGalleries?.invoke(it)
                                        return@onErrorReturn HomeGalleries(null, null)
                                    }
                                    .doOnNext {
                                        onSuccessHomeGalleries?.invoke(it)
                                    }
                                    .map {
                                        return@map store to it.promoGallery
                                    }
                                    .flatMap { (store, promotionShop) ->
                                        if (forceLoad) {
                                            categoryRepository.refresh(storeId = store.id, forceLoad)
                                                    .toSingleDefault(true)
                                                    .flatMapObservable {
                                                        Observable.just(Triple(store, promotionShop, false))
                                                    }
                                                    .onErrorReturn { t: Throwable ->
                                                        Timber.e("onErrorResumeNext ${t.toString()}")
                                                        Triple(store, promotionShop, true)
                                                    }
                                        } else {
                                            Observable.just(Triple(store, promotionShop, false))
                                        }

                                    }.switchMap { (store, promotionShop, refreshFail) ->
                                        categoryRepository.observeUniverses()
                                                .switchMap { categories ->
                                                    if (categories.isEmpty()) {
                                                        // No root categories, we try to download catalog
                                                        // If it fails, we display an empty list
                                                        categoryRepository.refresh(storeId = store.id, true)
                                                                .andThen(Observable.empty<List<ProductCategory>>())
                                                                .onErrorReturn { emptyList() }
                                                    } else {
                                                        Observable.just(categories)
                                                    }
                                                }
                                                .map {
                                                    SuccessResult(promotionShop, it, refreshFail)
                                                }

                                    }.onErrorReturn { t: Throwable ->
                                        Timber.e("onErrorResumeNextfinal ${t.toString()}")

                                        SuccessResult(null, emptyList(), false)
                                    }
                        }

                    } else {
                        Observable.just(StoreStatusExceptionResult(storeStatusException = StoreStatusException(it)))
                    }

                }
    }
}

sealed class GetUniversesUseCaseResult {
    object NoEcommerceStoreResult : GetUniversesUseCaseResult()
    data class StoreStatusExceptionResult(val storeStatusException: StoreStatusException) : GetUniversesUseCaseResult()
    data class SuccessResult(val promotionShop: Gallery?, val productCategories: List<ProductCategory>, val failedToLoad: Boolean) : GetUniversesUseCaseResult()

}
