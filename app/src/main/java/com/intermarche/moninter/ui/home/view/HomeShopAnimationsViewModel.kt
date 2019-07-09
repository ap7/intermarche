package com.intermarche.moninter.ui.home.view

import android.content.Context
import android.widget.LinearLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.HOME_V2
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping

class HomeShopAnimationsViewModel(shopAnimations: List<ShopAnimation>,
                                  private val listener: HomeShopAnimationsListener) : HomeShopAnimationsListener {
    private val layout = if (shopAnimations.size >= 2) {
        if (LocalFeatureFlipping.isFeatureActivated(HOME_V2)) R.layout.home_shop_animations_item_vertical else R.layout.home_shop_animations_item_vertical_legacy
    } else {
        if (LocalFeatureFlipping.isFeatureActivated(HOME_V2)) R.layout.home_shop_animations_item_horizontal else R.layout.home_shop_animations_item_horizontal_legacy
    }


    val animations = shopAnimations.map {
        HomeShopAnimationsItemViewModel(animation = it,
                                        listener = this,
                                        layout = layout)
    }

    val orientation =
            if (LocalFeatureFlipping.isFeatureActivated(HOME_V2)) {
                LinearLayout.HORIZONTAL
            } else {
                if (shopAnimations.size >= 2) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            }

    fun getAvailableLayoutManager(context: Context) = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)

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

