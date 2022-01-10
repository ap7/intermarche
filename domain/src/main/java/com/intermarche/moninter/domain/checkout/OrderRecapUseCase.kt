package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.ITM_SELLER_ID

class OrderRecapUseCase(val checkoutInfosRepository: CheckoutInfosRepository) {
    val orderRecap get() = checkoutInfosRepository.checkoutData.orderRecap

    fun getItmOrderId(): String? = orderRecap?.orders?.firstOrNull { it.seller.id == ITM_SELLER_ID }?.id

    var cartItems: List<Item>?
        get() {
            return checkoutInfosRepository.checkoutData.cartItems
        }
        set(value) {
            checkoutInfosRepository.checkoutData.cartItems = value
        }

    val hasEarnedStickers: Boolean get() = orderRecap?.valuations?.collectors?.isNotEmpty() == true

    fun getItmSellerItems(): List<Item> {
        return cartItems?.filter { it.seller?.id == ITM_SELLER_ID }
            ?: emptyList()
    }

    fun getMkpSellerItems(sellerId: String? = null): List<Item> {
        return cartItems?.filter { it.seller?.id == sellerId }
            ?: emptyList()
    }

    val hasMkpOrder: Boolean
        get() = orderRecap?.orders?.any { it.seller.id != ITM_SELLER_ID } ?: false

    fun getOrderType(): String {
        return if (getItmSellerItems().isNotEmpty() && hasMkpOrder) {
            "mixte"
        } else if (getItmSellerItems().isNotEmpty()) {
            "itm"
        } else if (hasMkpOrder) {
            "mkp"
        } else {
            ""
        }
    }

    val itmOrderTotalAmount: Double
        get() = orderRecap?.orders?.firstOrNull { it.seller.id == ITM_SELLER_ID }?.amount ?: 0.0
}
