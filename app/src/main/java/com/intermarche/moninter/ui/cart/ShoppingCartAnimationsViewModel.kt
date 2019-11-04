package com.intermarche.moninter.ui.cart

import android.app.ActionBar
import android.content.Context
import android.text.Layout
import android.text.Spanned
import android.view.ViewGroup
import androidx.databinding.Bindable
import androidx.databinding.Observable.OnPropertyChangedCallback
import androidx.databinding.ObservableBoolean
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.google.android.gms.common.data.DataBufferObserver.Observable
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType.*
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImageType.BACKGROUND
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImageType.FOREGROUND
import com.intermarche.moninter.tools.featureflipping.FeatureFlipping
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping.isJackpotEnabled
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.android.toHtmlSpanned
import timber.log.Timber

class ShoppingCartAnimationsViewModel(animations: List<ShopAnimation>,
                                      shoppingCartAnimationsListener: ShoppingCartAnimationsListener,
                                      override val layout: Int = R.layout.shopping_cart_animations,
                                      override val variable: Int = BR.model) : AutobindedViewModel {

    val hasAnimations: Boolean = animations.isNotEmpty()
    val onlyOneAnimation: Boolean = animations.size == 1
    val animations = animations.mapIndexed { index, anim -> ShoppingCartAnimationViewModel(animation = anim, listener = shoppingCartAnimationsListener) }
    fun getAvailableLayoutManager(context: Context): RecyclerView.LayoutManager = StaggeredGridLayoutManager(1, RecyclerView.HORIZONTAL)

}

class ShoppingCartAnimationViewModel(private val animation: ShopAnimation,
                                     private val listener: ShoppingCartAnimationsListener,
                                     override val layout: Int = R.layout.shopping_cart_animation,
                                     override val variable: Int = BR.model) : AutobindedViewModel {


    val backgroundUrl = if (animation.isJackpotGame) null else {
        animation.images.firstOrNull { it.type == BACKGROUND }?.url
    }
    val imageUrl = animation.images.firstOrNull { it.type == FOREGROUND }?.url
    val isJackpot = if (isJackpotEnabled()) animation.isJackpotGame else false
    val isChecked: ObservableBoolean = ObservableBoolean(animation.consentChecked)
    private val cta = animation.actions.find {
        it.type != URL_JACKPOT
    }

    init {
        isChecked.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: androidx.databinding.Observable?, propertyId: Int) {
                animation.consentChecked = isChecked.get()
                listener.onJackpotChecked(isChecked.get(), animation.id)
            }

        })
    }

    val hasCta: Boolean = cta != null
    fun getCtaText(context: Context): String {
        return cta?.text?.let {
            if (it.isEmpty()) {
                context.getString(R.string.shop_animation_text_cta_default)
            } else {
                it
            }
        } ?: ""
    }

    fun getConsentText(context: Context): Spanned {
        return context.getString(R.string.shop_animaton_text_consent).toHtmlSpanned()
    }

    fun onConsentTextClick() {
        val urlJackpot = animation.actions.firstOrNull {
            it.type == URL_JACKPOT
        }?.value
        if (urlJackpot != null) {
            listener.onGotoUrl(urlJackpot)
        }
    }

    private fun getTextAnimation(): Spanned {
        return if (isJackpot) {
            "<b>${animation.text}</b> ${animation.footerText ?: ""}".toHtmlSpanned()
        } else {
            animation.text.toHtmlSpanned()
        }
    }

    val text: CharSequence = getTextAnimation()

    fun onCta() {
        when (cta?.type) {
            SHOP -> listener.onGotoShop(cta.value)
            URL -> listener.onGotoUrl(cta.value)
        }
    }

    fun onJackpotChecked(checked: Boolean) {
        Timber.e("Jackpot Checked $checked")
        isChecked.set(checked)

    }
}

interface ShoppingCartAnimationsListener {
    fun onGotoShop(shopId: String)
    fun onGotoUrl(url: String)
    fun onJackpotChecked(checked: Boolean, animationId: Int)
}
