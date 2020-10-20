package com.intermarche.moninter.ui.home.view

import android.view.View
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import androidx.databinding.BindingAdapter
import com.bumptech.glide.request.RequestOptions
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.product.universes.ProductUniversesViewModel.HomeCategoryClickListener
import com.intermarche.moninter.ui.product.universes.view.getHomeImageUniverse


class HomeUniverseItemViewModel(val productCategory: ProductCategory, val listener: HomeCategoryClickListener?) : AutobindedViewModel {
    override val layout = R.layout.home_universe_item_view
    override val variable = BR.model
    val title = productCategory.name
    fun onCategoryClicked(v: View) {
        listener?.onCategoryClicked(productCategory = productCategory)
    }
}

class HomePromoGalleryItemViewModel(val gallery: Gallery, val listener: HomeCategoryClickListener?) : AutobindedViewModel {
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
    if (LocalFeatureFlipping.isUniversesImagesEnabled() && productCategory.imageHome != null) {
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
