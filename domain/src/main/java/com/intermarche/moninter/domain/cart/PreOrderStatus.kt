package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation

data class PreOrderStatus(
        val items: List<Item>,
        val totalLoyaltyBenefit: Double?,
        val totalDiscount: Double?,
        val animations: List<ShopAnimation>?)

