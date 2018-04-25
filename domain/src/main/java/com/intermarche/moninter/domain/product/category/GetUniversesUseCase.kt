package com.intermarche.moninter.domain.product.category

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.store.NoStoreException
import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.utils.Optional
import io.reactivex.Observable

class GetUniversesUseCase(private val categoryRepository: ProductCategoryRepository,
                          private val shopRepository: ShopRepository,
                          private val localPreferences: LocalPreferences) {

    fun execute(): Observable<Pair<HomeShop?, List<ProductCategory>>> = Observable.fromCallable {
        localPreferences.getDriveStore() ?: throw NoStoreException()
    }
            .map { store ->
                if (store.eCommerceIsAvailable()) store else throw NotECommerceStoreException()
            }
            .map { it.id }
            .flatMap { storeId ->
                shopRepository.getHomeShops(storeId)
                        .map { shops -> Pair(storeId, Optional(shops.promotionShop)) }
                        .toObservable()
            }
            .flatMap { (storeId, promotionShop) ->
                categoryRepository.observeUniverses()
                        .flatMap { categories ->
                            if (categories.isEmpty()) {
                                // No root categories, we try to download catalog
                                // If it fails, we display an empty list
                                categoryRepository.refresh(storeId)
                                        .andThen(Observable.empty<List<ProductCategory>>())
                                        .onErrorReturn { emptyList() }
                            } else {
                                Observable.just(categories)
                            }
                        }
                        .map { Pair(promotionShop.value, it) }
            }
}
