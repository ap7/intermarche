package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig

class OrderRecapUseCase(val checkoutInfosRepository: CheckoutInfosRepository) {
    val orderRecap get() = checkoutInfosRepository.checkoutData.orderRecap

    fun getItmOrderId(): String? = if (FeatureFlippingConfig.isMarketplacev2Enabled()) orderRecap?.orders?.firstOrNull { it.seller.id == ITM_SELLER_ID }?.id else checkoutInfosRepository.checkoutData.orderId

    var cartItems: List<Item>?
        get() {
            return checkoutInfosRepository.checkoutData.cartItems
        }
        set(value) {
            checkoutInfosRepository.checkoutData.cartItems = value
        }

    val hasEarnedStickers: Boolean get() = orderRecap?.valuations?.collectors?.isNotEmpty() == true

    fun getItmSellerItems(): List<Item> {
        return cartItems?.filter { if (FeatureFlippingConfig.isMarketplacev2Enabled()) it.seller?.id == ITM_SELLER_ID else !it.product.isMarketPlace }
                ?: emptyList()
    }

    fun getMkpSellerItems(sellerId: String? = null): List<Item> {
        return cartItems?.filter { if (FeatureFlippingConfig.isMarketplacev2Enabled()) it.seller?.id == sellerId else it.product.isMarketPlace }
                ?: emptyList()
    }

}