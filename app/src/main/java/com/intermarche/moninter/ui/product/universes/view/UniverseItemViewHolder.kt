package com.intermarche.moninter.ui.product.universes.view

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.intermarche.moninter.domain.dynamicui.DynamicUiItem
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors

data class UniverseItemViewHolder(
    val name: String,
    val imageUrl: String? = null,
    @DrawableRes val imageRes: Int? = null,
    val productCategory: ProductCategory?,
    private val dynamicUiItem: DynamicUiItem? = null,
    val dynamicUiId: String,
    private val isBold: Boolean = false,
    private val textColor: Color = ItmColors.defaultTextColor,
    val showHighLightText: Boolean = false,
) {
    fun isTextBold(): Boolean {
        return dynamicUiItem?.isBold ?: isBold
    }

    fun resolveTextColor(): Color {
        return dynamicUiItem?.textColor?.let {
            Color(it)
        } ?: textColor
    }

    val textAlignment = dynamicUiItem?.textAlignment
    val textSize = dynamicUiItem?.fontSize
}
