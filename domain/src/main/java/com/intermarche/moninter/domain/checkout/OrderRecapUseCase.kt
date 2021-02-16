package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig

class OrderRecapUseCase(val checkoutInfosRepository: CheckoutInfosRepository) {
    val orderRecap get() = checkoutInfosRepository.checkoutData.orderRecap

    fun getItmOrderId(): String? = if (FeatureFlippingConfig.isMarketplacev2Enabled()) orderRecap?.orders?.firstOrNull { it.seller.id == ITM_SELLER_ID }?.id else checkoutInfosRepository.checkoutData.orderId
}