package com.intermarche.moninter.ui.product.universes

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.ui.shared.widget.MixedDelegate

data class UiShop(val shop: HomeShop,
                  val labelResId: Int,
                  val imageResId: Int) : MixedDelegate.Item {

    override val viewType = R.id.type_universe_promotions
}

fun HomeShop.toUiShop() = UiShop(shop = this,
                                 labelResId = R.string.home_shop_promotions,
                                 imageResId = R.drawable.bg_universe_promotions)
