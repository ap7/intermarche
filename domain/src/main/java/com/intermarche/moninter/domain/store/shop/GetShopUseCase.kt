package com.intermarche.moninter.domain.store.shop

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.defaultCatalogType
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Single
import kotlinx.coroutines.rx2.rxSingle

class GetShopUseCase(
    private val shopRepository: ShopRepository,
    private val storesManager: UserStoresManager,
    private val localPreferences: LocalPreferences,
) {

    fun execute(shopId: String, imageUrl: String?): Single<Shop> {
        return rxSingle {
            localPreferences.getOnlyItmProductOptin()
        }.flatMap { onlyItmProductsOptin ->
            storesManager.getStoreOrError()
                .flatMap {
                    shopRepository.getShop(
                        it.id,
                        shopId,
                        imageUrl,
                        catalogType = if (onlyItmProductsOptin) {
                            listOf(CatalogType.PDV)
                        } else {
                            defaultCatalogType
                        },
                    )
                }
        }
    }
}
