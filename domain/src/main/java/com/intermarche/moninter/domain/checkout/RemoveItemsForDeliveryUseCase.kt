package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.Store

class RemoveItemsForDeliveryUseCase(
    private val checkoutInfosRepository: CheckoutInfosRepository,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
) {
    fun getItmItems(): List<ShoppingCart.Item> {
        return checkoutInfosRepository.checkoutData.deliveries.itmDeliveryMethods?.cart?.items
            ?: emptyList()
    }

    fun getClosedRayonItems(accessMode: Store.AccessMode?, slotId: Int?): List<ShoppingCart.Item> {
        val eans = checkoutInfosRepository.checkoutData.getSlot(slotId, accessMode)?.rayonTimeSlots
            ?.flatMap { it.productsIds ?: emptyList() }?.distinct() ?: emptyList()
        return getItmItems().filter { it.product.idProduit in eans }
    }

    fun getCumbersomeItems(): List<ShoppingCart.Item> {
        return getItmItems().filter { it.product.isCumbersome }
    }

    suspend fun removeCumbersomeItems() {
        quantityUpdateUseCase.addAllToCartNoSync(
            getCumbersomeItems().map {
                it.product to -it.quantityIncrementCount
            },
        )
    }
}
