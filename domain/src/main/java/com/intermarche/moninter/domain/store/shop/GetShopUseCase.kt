package com.intermarche.moninter.domain.store.shop

import com.intermarche.moninter.domain.LocalPreferences
import io.reactivex.Single


class GetShopUseCase(private val shopRepository: ShopRepository,
                     val localPreferences: LocalPreferences) {

    fun execute(shopId: String, imageUrl: String?): Single<Shop> {
        return shopRepository.getShop(localPreferences.getDriveStore()!!.id, shopId, imageUrl)
    }
}
