package com.intermarche.moninter.ui.shared.views

import android.animation.Animator
import android.animation.Animator.AnimatorListener
import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.view.ViewAnimationUtils
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.FrameLayout
import android.widget.TextSwitcher
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary.Model.EmptyCart
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary.Model.FilledCart
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.activityContext
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.setCompoundDrawables
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy

class ToolbarShoppingCartSummary : FrameLayout {

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    )

    private val priceView by bindView<TextView>(R.id.cart_summary_price)
    private val itemCountView: TextSwitcher by unsafeLazy {
        findViewById<TextSwitcher>(R.id.cart_summary_item_count).apply {
            setFactory {
                inflate(context, R.layout.toolbar_shopping_cart_summary_itemcount, null).apply {
                    layoutParams = LayoutParams(MATCH_PARENT, MATCH_PARENT)
                }
            }
        }
    }

    /* *********************************************
     * Animations
     * *********************************************/
    private val circularEffectLayer by bindView<View>(R.id.cart_summary_circular_effect_layer)

    private val addProductAnimations: Pair<Animation, Animation> by lazy {
        AnimationUtils.loadAnimation(context, R.anim.slide_out_up) to AnimationUtils.loadAnimation(
            context,
            R.anim.slide_in_up
        )
    }

    private val removeProductAnimations: Pair<Animation, Animation> by lazy {
        AnimationUtils.loadAnimation(
            context,
            R.anim.slide_out_down
        ) to AnimationUtils.loadAnimation(context, R.anim.slide_in_down)
    }

    /* *********************************************
     * Core methods
     * *********************************************/
    init {
        setOnClickListener {
            context.activityContext?.let { activity ->
                activity.goTo(
                    ShoppingCartActivity.createIntent(
                        activity
                    )
                )
            }
        }
    }

    /**
     * Remember what was the last value
     */
    private var lastModel: Model? = null

    fun update(model: Model) {
        when (model) {
            is Model.FilledCart -> displayFilledCart(model.price, model.productCount)
            is Model.UnavailableCart -> displayUnavailableCart()
            is Model.EmptyCart -> displayEmptyCart()
        }
        if (lastModel != null && lastModel != model) {
            // Show background blink when something was updated, but not on initial state
            showCircularAnimation()
        }

        lastModel = model
    }

    private fun displayFilledCart(price: String, count: Int) {
        val latestCount = (lastModel as? FilledCart)?.productCount ?: 0
        val wasEmpty = lastModel === EmptyCart
        val isInitial = lastModel == null

        itemCountView.apply {
            val (outAnim, inAnim) = when {
                isInitial -> null to null // Do not animate initial state
                wasEmpty -> addProductAnimations
                latestCount > count -> removeProductAnimations
                latestCount < count -> addProductAnimations
                else -> null to null // No count
            }
            outAnimation = outAnim
            inAnimation = inAnim
            show()
            setText(count.toString())
        }
        priceView.apply {
            wording = price
            setCompoundDrawables(top = R.drawable.ic_cart_summary)
            show()
        }
    }

    /**
     * Show a light circular "reveal" animation to show that the contents of the basket have changed
     */
    private fun showCircularAnimation() {
        if (!circularEffectLayer.isAttachedToWindow) return

        val animationCenterX = (itemCountView.x + itemCountView.measuredWidth / 2).toInt()
        val animationCenterY = (itemCountView.y + itemCountView.measuredHeight / 2).toInt()

        val circleAnimation = ViewAnimationUtils.createCircularReveal(
            circularEffectLayer,
            animationCenterX,
            animationCenterY,
            0f,
            measuredHeight.toFloat()
        )
        circleAnimation.addListener(object : AnimatorListener {
            override fun onAnimationRepeat(animation: Animator?) {
            }

            override fun onAnimationEnd(animation: Animator?) {
                circularEffectLayer.hide(animated = true)
            }

            override fun onAnimationCancel(animation: Animator?) {
                circularEffectLayer.hide(animated = false)
            }

            override fun onAnimationStart(animation: Animator?) {
                circularEffectLayer.show(animated = false)
            }
        })
        circleAnimation.start()
    }

    fun overrideOnClick(listener: OnClickListener?) {
        if (listener != null) setOnClickListener(listener)
    }

    /* *********************************************
     * Other states
     * *********************************************/

    private fun displayUnavailableCart() {
        itemCountView.hide()
        priceView.apply {
            setText(R.string.shopping_cart_summary_empty)
            setCompoundDrawables(top = R.drawable.ic_cart_summary_unavailable)
            show()
        }
    }

    private fun displayEmptyCart() {
        itemCountView.hide()
        priceView.apply {
            setText(R.string.shopping_cart_summary_empty)
            setCompoundDrawables(top = R.drawable.ic_cart_summary)
            show()
        }
    }

    sealed class Model {
        object EmptyCart : Model()
        object UnavailableCart : Model()
        data class FilledCart(val price: String, val productCount: Int) : Model()
    }
}
