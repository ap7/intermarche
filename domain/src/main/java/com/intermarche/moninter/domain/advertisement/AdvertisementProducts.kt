package com.intermarche.moninter.domain.advertisement

import com.intermarche.moninter.domain.cart.ShoppingCart

data class AdvertisementProducts(
    val backgroundUrl: String,
    val backgroundColor: String,
    val sourceProductIds: List<String>,
    val suggestedItems: List<ShoppingCart.Item> = emptyList(),
    val isUserConnected: Boolean = false,
)
