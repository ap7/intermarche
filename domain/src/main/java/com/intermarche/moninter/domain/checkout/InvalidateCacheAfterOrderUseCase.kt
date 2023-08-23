package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Observable

class InvalidateCacheAfterOrderUseCase(
    private val onlinePreferences: OnlinePreferences,
    private val storesManager: UserStoresManager,
    private val usualProductsRepository: ProductSearchRepository,
) {
    fun invalidateCacheAfterOrder(): Observable<Unit> {
        return (
            onlinePreferences.getAuthProfile()?.accountId?.let {
                storesManager.getStoreSafe()
                    .toObservable()
                    .flatMap { store ->
                        usualProductsRepository.invalidateCacheUsualProducts(
                            accountId = it,
                            store = store,
                        )
                    }
            } ?: Observable.error(Throwable())
            )
    }
}
