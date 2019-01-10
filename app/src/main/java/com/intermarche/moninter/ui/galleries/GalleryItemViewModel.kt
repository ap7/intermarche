package com.intermarche.moninter.ui.galleries

import android.view.View
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class GalleryItemViewModel(private val gallery: HomeShop,
                           override val layout: Int = R.layout.gallery_shop_item,
                           override val variable: Int = BR.model,
                           val onItemClick: ((HomeShop) -> Unit)? = null) : AutobindedViewModel {
    val imageUrl: String
        get() = gallery.images.mainImageUrl.orEmpty()

    val title: String
        get() = gallery.title

    val text: String
        get() = gallery.description.orEmpty()


    fun onItemClick(v: View) {
        onItemClick?.invoke(gallery)
    }
}