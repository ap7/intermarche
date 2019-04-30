package com.intermarche.moninter.ui.product.universes

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.ui.shared.widget.MixedDelegate

data class UiShop(val labelResId: Int,
                  val imageResIdPlaceHolder: Int,
                  val imageUrl: String?) : MixedDelegate.Item {

    override val viewType = R.id.type_universe_promotions
}

fun Gallery.toUiShop() = UiShop(
        imageUrl = imageUrl,
                labelResId = R . string . home_shop_promotions,
        imageResIdPlaceHolder = R.drawable.bg_universe_promotions)
