package com.intermarche.moninter.domain.store.shop

import com.intermarche.moninter.domain.LocalPreferences
import io.reactivex.Single


class GetHomeShopsUseCase(private val shopRepository: ShopRepository,
                          private val localPreferences: LocalPreferences) {

    fun execute(): Single<HomeShops> {
        return shopRepository.getHomeShops(localPreferences.getDriveStore()!!.id)
    }
}
