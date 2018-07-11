package com.intermarche.moninter.domain.store.shop

import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Single


class GetHomeShopsUseCase(private val shopRepository: ShopRepository,
                          private val storesManager: UserStoresManager) {

    fun execute(): Single<HomeShops> {
        return storesManager.getStoreOrError()
                .map {
                    if (!it.eCommerceIsAvailable()) {
                        throw NotECommerceStoreException
                    } else {
                        it.id
                    }
                }
                .flatMap { shopRepository.getHomeShops(it) }
                .onErrorReturn { HomeShops(emptyList()) }
    }
}
