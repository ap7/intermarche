package com.intermarche.moninter.domain.store.shop

import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Observable
import io.reactivex.Single
import timber.log.Timber


class GetHomeShopsUseCase(private val shopRepository: ShopRepository,
                          private val storesManager: UserStoresManager) {

    fun execute(): Observable<HomeShops> {
        return storesManager.observeStoreStatus()
                .switchMapSingle {
                    when {
                        it is StorePresent && it.store.eCommerceIsAvailable() -> shopRepository.getHomeShops(it.store.id)
                        else -> Single.just(HomeShops(emptyList()))
                    }
                }
                .onErrorReturn {
                    Timber.w(it)
                    HomeShops(emptyList())
                }
    }
}
