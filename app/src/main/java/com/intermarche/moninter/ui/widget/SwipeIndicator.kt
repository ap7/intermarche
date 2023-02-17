package com.intermarche.moninter.ui.widget

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.animation.Animation
import android.view.animation.DecelerateInterpolator
import android.view.animation.TranslateAnimation
import android.widget.FrameLayout
import com.intermarche.moninter.databinding.SwipeIndicatorLayoutBinding
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show

class SwipeIndicator(context: Context, attrs: AttributeSet? = null) : FrameLayout(context, attrs) {

    private val binding: SwipeIndicatorLayoutBinding

    init {
        binding = SwipeIndicatorLayoutBinding.inflate(LayoutInflater.from(context), this, true)
    }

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
            binding.leftIndicator.go(true)
        }

        override fun onAnimationStart(p0: Animation?) {
            binding.leftIndicator.show()
        }
    }

    private fun getRightAnimationListener() = object : Animation.AnimationListener {
        override fun onAnimationRepeat(p0: Animation?) {
        }

        override fun onAnimationEnd(p0: Animation?) {
            binding.rightIndicator.go(true)
            binding.leftIndicator.animation = leftAnimation
            binding.leftIndicator.animate()
        }

        override fun onAnimationStart(p0: Animation?) {
            binding.rightIndicator.show()
        }
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)

        if (!wasAnimated) {

            binding.rightIndicator.animation = rightAnimation

            binding.rightIndicator.animate()
            wasAnimated = true
        }
    }
}
