package com.intermarche.moninter.ui.home.view

import android.graphics.Color
import android.view.View
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.domain.dynamicui.DynamicUiItem
import com.intermarche.moninter.domain.dynamicui.DynamicUiItem.Position
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.home.v2.HomeUniversesViewModel
import com.intermarche.moninter.ui.product.universes.view.categoryIdToSmallImageRes



abstract class DynamicUiItemViewHolder(private val dynamicUiItem: DynamicUiItem?) : AutobindedViewModel {
    val isBold = dynamicUiItem?.isBold
    val textAlignment = dynamicUiItem?.textAlignment
    val textSize = dynamicUiItem?.fontSize
    val textColor = dynamicUiItem?.textColor?.let { Color.parseColor("#${it}") }
}


class HomeUniverseItemViewHolder: DynamicUiItemViewHolder {
    override val layout = R.layout.home_universe_item_view
    override val variable = BR.model

    val productCategory: ProductCategory?

    val title: String
    val imageUrl: String?
    val defaultImageRes: Int?
    val verticalPosition: Float

    constructor(productCategory: ProductCategory, dynamicUiItem: DynamicUiItem?): super(dynamicUiItem) {
        this.productCategory = productCategory

        title = productCategory.name
        imageUrl = if (FeatureFlippingConfig.isUniversesImagesEnabled()) productCategory.imageHome else null
        defaultImageRes = categoryIdToSmallImageRes(productCategory.id)

        verticalPosition = when(dynamicUiItem?.textPosition) {
            Position.CENTER -> 0.5f
            Position.BOTTOM -> 0.8f
            else -> 0.2f
        }
    }

    constructor(gallery: Gallery, dynamicUiItem: DynamicUiItem?): super(dynamicUiItem) {
        this.productCategory = null
        title = gallery.title
        imageUrl = if (dynamicUiItem?.backgroundImage?.isNotBlank() == true)
            "${BuildConfig.CDN_URL}${dynamicUiItem.backgroundImage}" else null
        defaultImageRes = R.drawable.bg_promo_home_gallery
        verticalPosition = when(dynamicUiItem?.textPosition) {
            Position.CENTER -> 0.5f
            Position.BOTTOM -> 0.8f
            else -> 0.2f
        }
    }
}
