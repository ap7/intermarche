package com.intermarche.moninter.ui.home.view

import android.view.View
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.ui.product.universes.view.localImageResId
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import androidx.databinding.BindingAdapter
import com.bumptech.glide.request.RequestOptions
import com.intermarche.moninter.ui.product.universes.ProductUniversesViewModel.HomeCategoryClickListener
import com.intermarche.moninter.ui.product.universes.view.localSmallImageResId


class HomeUniverseItemViewModel(val productCategory: ProductCategory, val listener: HomeCategoryClickListener?) : AutobindedViewModel {
    override val layout = R.layout.home_universe_item_view
    override val variable = BR.model
    val title = productCategory.name
    val image = productCategory.localSmallImageResId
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

@BindingAdapter("bind:imageCategoryHomeUrl")
fun loadImage(view: ImageView, url: String) {
    Glide.with(view.context).load(url).apply(RequestOptions().override(view.context.resources.getDimensionPixelSize(R.dimen.width_home_category), view.context.resources.getDimensionPixelSize(R.dimen.height_home_category)).centerCrop()).into(view)
}

@BindingAdapter("bind:imageCategoryHomeRes")
fun loadImage(view: ImageView, res: Int) {
    Glide.with(view.context).load(res).apply(RequestOptions().override(view.context.resources.getDimensionPixelSize(R.dimen.width_home_category), view.context.resources.getDimensionPixelSize(R.dimen.height_home_category)).centerCrop()).into(view)
}
