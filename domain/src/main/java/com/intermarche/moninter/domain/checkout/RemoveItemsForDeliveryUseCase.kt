package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.store.Store
import org.threeten.bp.ZonedDateTime

class RemoveItemsForDeliveryUseCase(
    private val checkoutInfosRepository: CheckoutInfosRepository,
    private val shoppingCart: ShoppingCart
) {

    fun getClosedRayonItems(accessMode: Store.AccessMode?, slotId: Int?): List<ShoppingCart.Item> {
        val eans = checkoutInfosRepository.checkoutData.getSlot(slotId, accessMode)?.rayonTimeSlots
            ?.flatMap { it.productsIds ?: emptyList() }?.distinct() ?: emptyList()
        return shoppingCart.filter { it.product.idProduit in eans }
    }

    fun getLoyaltyBenefitExpiredItems(
        accessMode: Store.AccessMode?,
        slotId: Int?
    ): List<ShoppingCart.Item> {
        val timeSlotStart = checkoutInfosRepository.checkoutData.getSlot(slotId, accessMode)?.start
        return shoppingCart.filter {
            it.product.benefits.any { benefit ->
                benefit is LoyaltyCardBenefit && benefit.expirationDate?.isBefore(timeSlotStart) ?: false
            }
        }
    }

    fun getCumbersomeItems(): List<ShoppingCart.Item> {
        return shoppingCart.getItems(CartType.ITM).filter { it.product.isCumbersome }
    }

    fun removeCumbersomeItems() {
        shoppingCart.delete(getCumbersomeItems())
    }

    fun getBenefitExpirationDate(): ZonedDateTime? {
        return shoppingCart.getItems().mapNotNull { item ->
            item.product.benefits.filter { it is LoyaltyCardBenefit }
                .map { (it as LoyaltyCardBenefit).expirationDate as ZonedDateTime }.minOrNull()
        }.minOrNull() // TODO Test unitaire CF PR 694
    }
}
