package com.intermarche.moninter.domain.store.shop

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import io.reactivex.Single


class GetHomeShopsUseCase(private val shopRepository: ShopRepository,
                          private val localPreferences: LocalPreferences) {

    fun execute(): Single<HomeShops> {
        return localPreferences.getDriveStore().let { store ->
            if (store?.eCommerceIsAvailable() == true)
                shopRepository.getHomeShops(store.id)
            else
                Single.just(HomeShops(emptyList()))
        }
    }
}
