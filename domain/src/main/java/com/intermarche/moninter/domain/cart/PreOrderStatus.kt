package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.cart.ShoppingCart.Item

data class PreOrderStatus(
        val items: List<Item>,
        val totalLoyaltyBenefit: Double?,
        val totalDiscount: Double?)

