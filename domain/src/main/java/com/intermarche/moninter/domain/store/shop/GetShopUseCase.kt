package com.intermarche.moninter.domain.store.shop

import com.intermarche.moninter.domain.cart.defaultCatalogType
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Single

class GetShopUseCase(
    private val shopRepository: ShopRepository,
    private val storesManager: UserStoresManager,
) {
    fun execute(shopId: String, imageUrl: String?): Single<Shop> =
        storesManager.getStoreOrError()
            .flatMap {
                shopRepository.getShop(
                    it.id,
                    shopId,
                    imageUrl,
                    catalogType = defaultCatalogType,
                )
            }
}
