package com.intermarche.moninter.ui.cart

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart

data class CartUiState(
    val exceededItems: List<ShoppingCart.Item>? = null,
    val unavailableServicePromoItems: List<ShoppingCart.Item>? = null,
    val stockChangedItems: List<ShoppingCart.Item>? = null,
    val totalProductsCount: Int = 0,
    val totalPrice: Double = 0.0,
    val savings: Double? = null,
    val cartsCount: Int = 0,
    val loading: Boolean = false,
    val footerActionLabel: Int = R.string.op_cart_footer_validate,
    val showNewLayout: Boolean = false
)
