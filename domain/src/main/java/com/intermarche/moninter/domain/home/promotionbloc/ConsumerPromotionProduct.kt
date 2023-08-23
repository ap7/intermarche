package com.intermarche.moninter.domain.home.promotionbloc

import androidx.annotation.Keep
import com.intermarche.moninter.domain.product.Product

@Keep
data class ConsumerPromotionProduct(
    val products: List<Product>,
)
