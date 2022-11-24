package com.intermarche.moninter.ui.cart.advertising

import androidx.annotation.ColorInt
import com.intermarche.moninter.domain.cart.ShoppingCart

data class BannerWithProductsUiState(
    val backgroundUrl: String,
    @ColorInt val backgroundColor: Int,
    val items: List<ShoppingCart.Item>
)
