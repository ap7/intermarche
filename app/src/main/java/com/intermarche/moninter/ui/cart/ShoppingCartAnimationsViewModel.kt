package com.intermarche.moninter.ui.cart

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType.SHOP
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType.URL
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImageType.BACKGROUND
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImageType.FOREGROUND
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.android.toHtmlSpanned

class ShoppingCartAnimationsViewModel(animations: List<ShopAnimation>,
                                      shoppingCartAnimationsListener: ShoppingCartAnimationsListener,
                                      override val layout: Int = R.layout.shopping_cart_animations,
                                      override val variable: Int = BR.model) : AutobindedViewModel {

    val hasAnimations: Boolean = animations.isNotEmpty()

    val animations = animations.map { ShoppingCartAnimationViewModel(it, shoppingCartAnimationsListener) }

    val itemSize = if (animations.size == 1) 1.0 else .90
}

class ShoppingCartAnimationViewModel(animation: ShopAnimation,
                                     private val listener: ShoppingCartAnimationsListener,
                                     override val layout: Int = R.layout.shopping_cart_animation,
                                     override val variable: Int = BR.model) : AutobindedViewModel {

    val backgroundUrl = animation.images.firstOrNull { it.type == BACKGROUND }?.url
    val imageUrl = animation.images.firstOrNull { it.type == FOREGROUND }?.url

    private val cta = animation.actions.firstOrNull()

    val hasCta: Boolean = cta != null
    val ctaText: String = cta?.text ?: ""

    val text: CharSequence = animation.text.toHtmlSpanned()

    fun onCta() {
        when (cta?.type) {
            SHOP -> listener.onGotoShop(cta.value)
            URL -> listener.onGotoUrl(cta.value)
        }
    }
}

interface ShoppingCartAnimationsListener {
    fun onGotoShop(shopId: String)
    fun onGotoUrl(url: String)
}