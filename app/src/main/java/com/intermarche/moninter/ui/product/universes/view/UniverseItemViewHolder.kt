package com.intermarche.moninter.ui.product.universes.view

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.dynamicui.DynamicUiItem
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.home.view.DynamicUiItemViewHolder

class UniverseItemViewHolder(
    val name: String,
    val imageUrl: String? = null,
    val gridImageUrl: String? = null,
    val imagePlaceHolder: Int,
    val imageGridPlaceHolder: Int,
    val onClick: (productCategory: ProductCategory?) -> Unit,
    val productCategory: ProductCategory?,
    dynamicUiItem: DynamicUiItem? = null,
    val dynamicUiId: String,
    var isGrid: Boolean = true,
    override var layout: Int = if (isGrid) R.layout.product_universes_grid_item else R.layout.product_universes_item,
    override val variable: Int = BR.model
) : DynamicUiItemViewHolder(dynamicUiItem = dynamicUiItem) {
    fun onItemClick() {
        onClick.invoke(productCategory)
    }
}
