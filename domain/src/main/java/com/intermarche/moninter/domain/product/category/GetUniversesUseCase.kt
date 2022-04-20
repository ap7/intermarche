package com.intermarche.moninter.domain.product.category

import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Observable

class GetUniversesUseCase(
    private val categoryRepository: ProductCategoryRepository,
    private val storesManager: UserStoresManager,
) {
    fun execute(): Observable<List<ProductCategory>> {
        return storesManager.observeStoreStatusSafe()
            .distinctUntilChanged()
            .filter {
                it.isPresent
            }
            .map {
                it.get().store
            }
            .distinctUntilChanged()
            .flatMap {
                if (!it.eCommerceIsAvailable()) {
                    Observable.just(emptyList())
                } else {
                    categoryRepository.observeUniverses()
                        .switchMap { categories ->
                            if (categories.isEmpty()) {
                                // No root categories, we try to download catalog
                                // If it fails, we display an empty list
                                categoryRepository.refresh(storeId = it.id, true)
                                    .andThen(Observable.empty<List<ProductCategory>>())
                                    .onErrorReturn { emptyList() }
                            } else {
                                Observable.just(categories)
                            }
                        }
                        .onErrorReturn { t: Throwable ->
                            emptyList<ProductCategory>()
                        }
                }
            }
    }
}
