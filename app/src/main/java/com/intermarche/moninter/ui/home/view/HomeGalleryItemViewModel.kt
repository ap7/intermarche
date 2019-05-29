package com.intermarche.moninter.ui.home.view

import android.view.View
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.HOME_V2
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class HomeGalleryItemViewModel(private val gallery: HomeShop,
                               override val layout: Int = if (LocalFeatureFlipping.isFeatureActivated(HOME_V2)) R.layout.home_galleries_item else R.layout.home_galleries_item_legacy,
                               override val variable: Int = BR.model,
                               val onItemClick: ((HomeShop) -> Unit)? = null) : AutobindedViewModel {
    val imageUrl: String
        get() = gallery.images.mainImageUrl.orEmpty()

    val text: String
        get() = gallery.title


    fun onItemClick(v: View) {
        onItemClick?.invoke(gallery)
    }
}