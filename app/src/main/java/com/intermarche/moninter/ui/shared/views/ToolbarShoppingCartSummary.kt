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
import com.intermarche.moninter.ui.RouterActivity
import com.intermarche.moninter.ui.cart.ShoppingCartActivity
import com.intermarche.moninter.utils.activityContext
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.setCompoundDrawables
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy

class ToolbarShoppingCartSummary : FrameLayout {

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet, defStyleAttr: Int) : super(context, attrs, defStyleAttr)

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
        AnimationUtils.loadAnimation(context, R.anim.slide_out_down) to AnimationUtils.loadAnimation(context, R.anim.slide_in_down)
    }

    private val removeProductAnimations: Pair<Animation, Animation> by lazy {
        AnimationUtils.loadAnimation(context, R.anim.slide_out_up) to AnimationUtils.loadAnimation(context, R.anim.slide_in_up)
    }


    /* *********************************************
     * Core methods
     * *********************************************/
    init {
        setOnClickListener {
            context.activityContext?.let { RouterActivity.goTo(it, ShoppingCartActivity.createIntent(it)) }
        }
    }

    fun update(model: Model) {
        when (model) {
            is Model.FilledCart -> displayFilledCart(model.price, model.productCount)
            is Model.UnavailableCart -> displayUnavailableCart()
            is Model.EmptyCart -> displayEmptyCart()
        }
    }

    /**
     * Last value, used to determine which animation to play on each case
     */
    private var displayedCount: Int? = null

    private fun displayFilledCart(price: String, count: Int) {
        val latestCount = this.displayedCount
        itemCountView.apply {
            val (outAnim, inAnim) = when {
                latestCount == null -> null to null
                latestCount > count -> removeProductAnimations
                latestCount < count -> addProductAnimations
                else -> null to null
            }
            outAnimation = outAnim
            inAnimation = inAnim
            setText(count.toString())
            show()
        }
        priceView.apply {
            text = price
            setCompoundDrawables(top = R.drawable.ic_cart_summary)
            show()
        }
        if (displayedCount != null && displayedCount != count) {
            showCircularAnimation()
        }

        this.displayedCount = count
    }

    /**
     * Show a light circular "reveal" animation to show that the contents of the basket have changed
     */
    private fun showCircularAnimation() {
        val animationCenterX = (itemCountView.x + itemCountView.measuredWidth / 2).toInt()
        val animationCenterY = (itemCountView.y + itemCountView.measuredHeight / 2).toInt()

        val circleAnimation = ViewAnimationUtils.createCircularReveal(circularEffectLayer, animationCenterX, animationCenterY, 0f, measuredHeight.toFloat())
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
        class EmptyCart : Model()
        class UnavailableCart : Model()
        class FilledCart(val price: String, val productCount: Int) : Model()
    }

}

