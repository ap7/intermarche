package com.intermarche.moninter.ui.home.view

import android.widget.LinearLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation

class HomeShopAnimationsViewModel(shopAnimations: List<ShopAnimation>,
                                  private val listener: HomeShopAnimationsListener) : HomeShopAnimationsListener {
    private val layout = if (shopAnimations.size >= 2) {
        R.layout.home_shop_animations_item_vertical

    } else {
        R.layout.home_shop_animations_item_horizontal

    }


    val animations = shopAnimations.map {
        HomeShopAnimationsItemViewModel(animation = it,
                                        listener = this,
                                        layout = layout)
    }

    val orientation = if (shopAnimations.size >= 2) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL

    /* *****************************************************
     * Listener
     * *****************************************************/
    override fun onGotoUrl(url: String) {
        listener.onGotoUrl(url)
    }

    override fun onGotoShop(shopId: String) {
        listener.onGotoShop(shopId)
    }
}

