package com.intermarche.moninter.ui.cart.advertising

import androidx.annotation.ColorInt
import com.intermarche.moninter.ui.product.productcell.ProductCellViewModel

data class BannerWithProductsUiState(
    val backgroundUrl: String,
    @ColorInt val backgroundColor: Int,
    val items: List<ProductCellViewModel>,
)
