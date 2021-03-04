package com.intermarche.moninter.ui.home.view

import android.graphics.Color
import android.view.View
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import androidx.databinding.BindingAdapter
import com.intermarche.moninter.domain.dynamicui.DynamicUiItem
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.home.v2.HomeUniversesViewModel
import com.intermarche.moninter.ui.product.universes.view.getHomeImageUniverse


abstract class DynamicUiItemViewHolder(private val dynamicUiItem: DynamicUiItem?) : AutobindedViewModel {
    val isBold = dynamicUiItem?.isBold
    val textAlignment = dynamicUiItem?.textAlignment
    val textSize = dynamicUiItem?.fontSize
    val textColor = dynamicUiItem?.textColor?.let { Color.parseColor("#${it}") }
}

class HomeUniverseItemViewHolder(val productCategory: ProductCategory, val listener: HomeUniversesViewModel.HomeCategoryClickListener?, dynamicUiItem: DynamicUiItem?) : DynamicUiItemViewHolder(dynamicUiItem) {
    override val layout = R.layout.home_universe_item_view
    override val variable = BR.model
    val title = productCategory.name
    fun onCategoryClicked(v: View) {
        listener?.onCategoryClicked(productCategory = productCategory)
    }
}

sealed class BaseHomeItem(open val idDynamicUi: String,
                          open val name: String)

data class HomeCategory(val productCategory: ProductCategory) : BaseHomeItem(idDynamicUi = productCategory.id.toString(), name = productCategory.name)
data class HomeGalleyItem(val gallery: Gallery, override val idDynamicUi: String) : BaseHomeItem(idDynamicUi = idDynamicUi, name = gallery.title)

class HomePromoGalleryItemViewHolder(val gallery: Gallery, val listener: HomeUniversesViewModel.HomeCategoryClickListener?, dynamicUiItem: DynamicUiItem?) : DynamicUiItemViewHolder(dynamicUiItem) {
    override val layout = R.layout.home_promo_gallery_item_view
    override val variable = BR.model
    val title = gallery.title
    val image = gallery.imageUrl
    fun onPromoGalleryClicked(v: View) {
        listener?.onPromoGalleryClicked(gallery)

    }
}


@BindingAdapter("bind:imageCategoryHomeRes")
fun loadImage(view: ImageView, productCategory: ProductCategory) {
    if (FeatureFlippingConfig.isUniversesImagesEnabled() && productCategory.imageHome != null) {
        productCategory.imageHome?.let {
            Glide.with(view.context).load(it).into(view)
        } ?: kotlin.run {
            loadLocalImage(view, productId = productCategory.id)
        }
    } else {
        loadLocalImage(view, productId = productCategory.id)
    }
}

fun loadLocalImage(view: ImageView, productId: Int) {
    val drawable = getHomeImageUniverse(view.context, productId)
    view.setImageDrawable(drawable)
}
