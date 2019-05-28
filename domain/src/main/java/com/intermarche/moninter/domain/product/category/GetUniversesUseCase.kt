package com.intermarche.moninter.domain.product.category

import android.graphics.Path.Op
import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.domain.store.shop.HomeGalleries
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.store.user.toStoreOrException
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.TimeFormatter
import io.reactivex.Observable
import io.reactivex.ObservableSource
import io.reactivex.Single
import timber.log.Timber

class GetUniversesUseCase(private val categoryRepository: ProductCategoryRepository,
                          private val shopRepository: ShopRepository,
                          private val storesManager: UserStoresManager) {

    fun execute(forceLoad: Boolean = false): Observable<Triple<Gallery?, List<ProductCategory>, Boolean>> {
        var storeIdLocal = ""
        return storesManager.observeStoreStatus()
                .map { storeStatus ->
                    val store = storeStatus.toStoreOrException()
                    if (store.eCommerceIsAvailable()) store.id else throw NotECommerceStoreException
                }
                .flatMapSingle { storeId ->
                    storeIdLocal = storeId
                    shopRepository.getShopGalleries(storeId, forceLoad)
                            .onErrorReturn {
                                Timber.e("getShopGalleries${it.toString()}")
                                return@onErrorReturn HomeGalleries(null, null)
                            }
                            .map {
                                return@map storeId to it.promoGallery
                            }

                }
                .onErrorResumeNext { t: Throwable ->
                    if (t is NotECommerceStoreException || t is StoreStatusException) {
                        return@onErrorResumeNext Observable.error<Pair<String, Gallery>>(t)
                    } else {
                        return@onErrorResumeNext Observable.just(Pair(storeIdLocal, null))
                    }
                }
                .flatMapSingle { (storeId, promotionShop) ->
                    if (forceLoad) {
                        categoryRepository.refresh(storeId, forceLoad)
                                .andThen(Single.just(Triple(storeId, promotionShop, false)))
                                .onErrorReturn { Triple(storeId, promotionShop, true) }
                    } else {
                        Single.just(Triple(storeId, promotionShop, false))
                    }

                }
                .switchMap { (storeId, promotionShop, refreshFail) ->
                    categoryRepository.observeUniverses()
                            .switchMap { categories ->
                                if (categories.isEmpty()) {
                                    // No root categories, we try to download catalog
                                    // If it fails, we display an empty list
                                    categoryRepository.refresh(storeId, true)
                                            .andThen(Observable.empty<List<ProductCategory>>())
                                            .onErrorReturn { emptyList() }
                                } else {
                                    Observable.just(categories)
                                }
                            }
                            .map {
                                Triple(promotionShop, it, refreshFail)
                            }
                }
    }
}
