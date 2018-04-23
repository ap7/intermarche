package com.intermarche.moninter.domain.store.shop

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import io.reactivex.Single


class GetHomeShopsUseCase(private val shopRepository: ShopRepository,
                          private val localPreferences: LocalPreferences) {

    fun execute(): Single<HomeShops> {
        return if (localPreferences.getDriveStore()!!.eCommerceIsAvailable())
                   shopRepository.getHomeShops(localPreferences.getDriveStore()!!.id)
               else Single.just(HomeShops(emptyList()))
    }
}
