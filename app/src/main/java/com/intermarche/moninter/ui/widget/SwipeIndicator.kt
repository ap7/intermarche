package com.intermarche.moninter.ui.widget

import android.content.Context
import android.util.AttributeSet
import android.view.animation.Animation
import android.view.animation.DecelerateInterpolator
import android.view.animation.TranslateAnimation
import android.widget.FrameLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show
import kotlinx.android.synthetic.main.swipe_indicator_layout.view.*

class SwipeIndicator(context: Context, attrs: AttributeSet? = null) : FrameLayout(context, attrs) {
    private var wasAnimated = false

    private val leftAnimation: TranslateAnimation by lazy {

        TranslateAnimation(-200F, -80F, 0F, 0F).apply {
            duration = 600
            setAnimationListener(getLeftAnimationListener())
            fillAfter = true
            interpolator = DecelerateInterpolator(1.5F)
        }
    }

    private val rightAnimation: TranslateAnimation by lazy {
        TranslateAnimation(200F, 80F, 0F, 0F).apply {
            duration = 600
            setAnimationListener(getRightAnimationListener())
            fillAfter = true
            interpolator = DecelerateInterpolator(1.5F)
        }
    }

    private fun getLeftAnimationListener() = object : Animation.AnimationListener {
        override fun onAnimationRepeat(p0: Animation?) {
        }

        override fun onAnimationEnd(p0: Animation?) {
            left_indicator.go(true)
        }

        override fun onAnimationStart(p0: Animation?) {
            left_indicator.show()
        }
    }

    private fun getRightAnimationListener() = object : Animation.AnimationListener {
        override fun onAnimationRepeat(p0: Animation?) {
        }

        override fun onAnimationEnd(p0: Animation?) {
            right_indicator.go(true)
            left_indicator.animation = leftAnimation
            left_indicator.animate()
        }

        override fun onAnimationStart(p0: Animation?) {
            right_indicator.show()
        }
    }

    init {
        inflate(context, R.layout.swipe_indicator_layout, this)
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)

        if (!wasAnimated) {

            right_indicator.animation = rightAnimation

            right_indicator.animate()
            wasAnimated = true
        }
    }
}
