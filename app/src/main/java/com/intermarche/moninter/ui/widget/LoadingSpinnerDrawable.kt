package com.intermarche.moninter.ui.widget

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ValueAnimator
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.Animatable
import android.graphics.drawable.Drawable
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.LinearInterpolator

class LoadingSpinnerDrawable
/**
 *
 * @param animatedView View to be animated
 * @param borderWidth The width of the spinning bar
 * @param arcColor The color of the spinning bar
 */
(private var animatedView: View?, private val borderWidth: Float, arcColor: Int) :
    Drawable(),
    Animatable {
    private var valueAnimatorAngle: ValueAnimator? = null
    private var valueAnimatorSweep: ValueAnimator? = null
    private val animatorSet: AnimatorSet?

    private val fbounds = RectF()
    private val paint = Paint()
    private var currentGlobalAngle = 0f
    private var currentSweepAngle = 0f
    private var currentGlobalAngleOffset = 0f

    private var modeAppearing = false
    private var running = false

    private var shouldDraw = false

    init {

        paint.isAntiAlias = true
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = borderWidth
        paint.color = arcColor

        setupAnimations()

        shouldDraw = true

        animatorSet = AnimatorSet()
    }

    override fun onBoundsChange(bounds: Rect) {
        super.onBoundsChange(bounds)
        fbounds.left = bounds.left + borderWidth / 2f + .5f
        fbounds.right = bounds.right - borderWidth / 2f - .5f
        fbounds.top = bounds.top + borderWidth / 2f + .5f
        fbounds.bottom = bounds.bottom - borderWidth / 2f - .5f
    }

    /**
     * Start the animation
     */
    override fun start() {
        if (isRunning) {
            return
        }

        running = true

        animatorSet!!.playTogether(valueAnimatorAngle, valueAnimatorSweep)
        animatorSet.start()
    }

    /**
     * Stops the animation
     */
    override fun stop() {
        if (!isRunning) {
            return
        }

        running = false
        animatorSet!!.cancel()
    }

    /**
     * Method the inform if the animation is in process
     *
     * @return
     */
    override fun isRunning(): Boolean {
        return running
    }

    /**
     * Method called when the drawable is going to draw itself.
     * @param canvas
     */
    override fun draw(canvas: Canvas) {
        var startAngle = currentGlobalAngle - currentGlobalAngleOffset
        var sweepAngle = currentSweepAngle

        if (!modeAppearing) {
            startAngle += sweepAngle
            sweepAngle = 360f - sweepAngle - MIN_SWEEP_ANGLE
        } else {
            sweepAngle += MIN_SWEEP_ANGLE
        }

        canvas.drawArc(fbounds, startAngle, sweepAngle, false, paint)
    }

    override fun setAlpha(alpha: Int) {
        paint.alpha = alpha
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        paint.colorFilter = colorFilter
    }

    override fun getOpacity(): Int {
        return PixelFormat.TRANSPARENT
    }

    /**
     * Set up all the animations. There are two animation: Global angle animation and sweep animation.
     */
    private fun setupAnimations() {
        valueAnimatorAngle = ValueAnimator.ofFloat(0f, 360f)
        valueAnimatorAngle!!.interpolator = ANGLE_INTERPOLATOR
        valueAnimatorAngle!!.duration = ANGLE_ANIMATOR_DURATION.toLong()
        valueAnimatorAngle!!.repeatCount = ValueAnimator.INFINITE
        valueAnimatorAngle!!.addUpdateListener { animation ->
            currentGlobalAngle = animation.animatedValue as Float
        }

        valueAnimatorSweep = ValueAnimator.ofFloat(0f, 360f - 2 * MIN_SWEEP_ANGLE)
        valueAnimatorSweep!!.interpolator = SWEEP_INTERPOLATOR
        valueAnimatorSweep!!.duration = SWEEP_ANIMATOR_DURATION.toLong()
        valueAnimatorSweep!!.repeatCount = ValueAnimator.INFINITE
        valueAnimatorSweep!!.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationRepeat(animation: Animator) {
                toggleAppearingMode()
                shouldDraw = false
            }
        })

        valueAnimatorSweep!!.addUpdateListener { animation ->
            currentSweepAngle = animation.animatedValue as Float

            if (currentSweepAngle < 5) {
                shouldDraw = true
            }

            if (shouldDraw) {
                animatedView?.invalidate()
            }
        }
    }

    /**
     * This method is called in every repetition of the animation, so the animation make the sweep
     * growing and then make it shirinking.
     */
    private fun toggleAppearingMode() {
        modeAppearing = !modeAppearing

        if (modeAppearing) {
            currentGlobalAngleOffset = (currentGlobalAngleOffset + MIN_SWEEP_ANGLE * 2) % 360
        }
    }

    fun dispose() {
        if (valueAnimatorAngle != null) {
            valueAnimatorAngle!!.end()
            valueAnimatorAngle!!.removeAllUpdateListeners()
            valueAnimatorAngle!!.cancel()
        }

        valueAnimatorAngle = null

        if (valueAnimatorSweep != null) {
            valueAnimatorSweep!!.end()
            valueAnimatorSweep!!.removeAllUpdateListeners()
            valueAnimatorSweep!!.cancel()
        }

        valueAnimatorSweep = null

        if (animatorSet != null) {
            animatorSet.end()
            animatorSet.cancel()
        }
        animatedView = null
    }

    companion object {
        private val ANGLE_INTERPOLATOR = LinearInterpolator()
        private val SWEEP_INTERPOLATOR = AccelerateDecelerateInterpolator()
        private val ANGLE_ANIMATOR_DURATION = 2000
        private val SWEEP_ANIMATOR_DURATION = 700
        private val MIN_SWEEP_ANGLE = 50f
    }
}
