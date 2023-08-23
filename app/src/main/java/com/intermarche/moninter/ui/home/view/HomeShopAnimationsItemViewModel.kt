package com.intermarche.moninter.ui.home.view

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType.SHOP
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType.URL
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImageType.BACKGROUND
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImageType.FOREGROUND
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class HomeShopAnimationsItemViewModel(
    val animation: ShopAnimation,
    private val listener: HomeShopAnimationsListener,
    override val layout: Int = R.layout.home_shop_animations_item_horizontal,
    override val variable: Int = BR.model,
) : AutobindedViewModel {

    val backgroundUrl = animation.images.firstOrNull { it.type == BACKGROUND }?.url
    val foregroundUrl = animation.images.firstOrNull { it.type == FOREGROUND }?.url
    val text = animation.text
    val currentAction = animation.actions.firstOrNull()

    fun onLaunchAction() {
        when (currentAction?.type) {
            URL -> listener.onGotoUrl(currentAction.value)
            SHOP -> listener.onGotoShop(currentAction.value)
            ShopAnimationActionType.URL_JACKPOT, null -> Unit
        }
    }
}

interface HomeShopAnimationsListener {
    fun onGotoUrl(url: String)
    fun onGotoShop(shopId: String)
}
