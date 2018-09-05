package com.intermarche.moninter.domain.product.category

import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.store.user.toStoreOrException
import com.intermarche.moninter.utils.Optional
import io.reactivex.Observable
import io.reactivex.Single

class GetUniversesUseCase(private val categoryRepository: ProductCategoryRepository,
                          private val shopRepository: ShopRepository,
                          private val storesManager: UserStoresManager) {

    fun execute(forceLoad: Boolean = false): Observable<Triple<HomeShop?, List<ProductCategory>, Boolean>> {
        return storesManager.observeStoreStatus()
                .map { storeStatus ->
                    val store = storeStatus.toStoreOrException()
                    if (store.eCommerceIsAvailable()) store.id else throw NotECommerceStoreException
                }
                .flatMapSingle { storeId ->
                    shopRepository.getHomeShops(storeId, forceLoad)
                            .map { shops ->
                                storeId to Optional(shops.promotionShop)
                            }
                }.flatMapSingle { (storeId, promotionShop) ->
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
                                Triple(promotionShop.value, it, refreshFail)
                            }
                }
    }
}
