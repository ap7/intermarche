package com.intermarche.moninter.ui.home.view

import android.content.Context
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class HomeShopAnimationsViewModel(
    shopAnimations: List<ShopAnimation>,
    private val listener: HomeShopAnimationsListener,
) : HomeShopAnimationsListener, AutobindedViewModel {
    override val layout = R.layout.home_animation_container

    override val variable: Int = BR.model

    val animations = shopAnimations.map {
        HomeShopAnimationsItemViewModel(
            animation = it,
            listener = this,
            layout = if (shopAnimations.size >= 2) {
                R.layout.home_shop_animations_item_vertical
            } else {
                R.layout.home_shop_animations_item_horizontal
            },
        )
    }

    fun getAvailableLayoutManager(context: Context) =
        LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)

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
