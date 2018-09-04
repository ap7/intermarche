package com.intermarche.moninter.domain.product.category

import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.store.user.toStoreOrException
import com.intermarche.moninter.utils.Optional
import io.reactivex.Observable

class GetUniversesUseCase(private val categoryRepository: ProductCategoryRepository,
                          private val shopRepository: ShopRepository,
                          private val storesManager: UserStoresManager) {

    fun execute(forceLoad: Boolean = false): Observable<Triple<HomeShop?, List<ProductCategory>, Boolean>> {
        var needForceLoaded = forceLoad
        var failedToRefresh = false
        return storesManager.observeStoreStatus()
                .map { storeStatus ->
                    val store = storeStatus.toStoreOrException()
                    if (store.eCommerceIsAvailable()) store.id else throw NotECommerceStoreException
                }
                .flatMapSingle { storeId ->
                    shopRepository.getHomeShops(storeId, needForceLoaded)
                            .map { shops ->
                                if (shops.failedToRefresh) failedToRefresh = shops.failedToRefresh
                                storeId to Optional(shops.promotionShop)
                            }
                }
                .flatMap { (storeId, promotionShop) ->
                    categoryRepository.observeUniverses()
                            .flatMap { categories ->
                                if (categories.isEmpty() || needForceLoaded) {
                                    needForceLoaded = false //after loading the refresh send an event in observeUniverses, changing the needForceLoaded to false, avoid a loop
                                    // No root categories, we try to download catalog
                                    // If it fails, we display an empty list
                                    categoryRepository.refresh(storeId, true)
                                            .andThen(if (!categories.isEmpty()) Observable.just(categories) else Observable.empty<List<ProductCategory>>())
                                            .onErrorReturn {
                                                if (!categories.isEmpty()) {
                                                    failedToRefresh = true
                                                    categories
                                                } else emptyList()
                                            }
                                } else {
                                    Observable.just(categories)
                                }
                            }
                            .map { Triple(promotionShop.value, it, failedToRefresh) }
                }
    }
}
