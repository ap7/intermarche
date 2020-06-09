package com.intermarche.moninter.ui.widget

import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.appcompat.widget.AppCompatButton
import android.util.AttributeSet
import android.view.View
import android.view.View.OnClickListener
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.databinding.BindingMethod
import androidx.databinding.BindingMethods
import com.apptentive.android.sdk.model.EventPayload.EventLabel
import com.apptentive.android.sdk.network.HttpRequest.Injector
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.di.DaggerAppComponent
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.ui.widget.LoadingButton.State.IDLE
import com.intermarche.moninter.ui.widget.LoadingButton.State.PROGRESS
import com.intermarche.moninter.ui.widget.LoadingButton.State.STOPPED
import com.intermarche.moninter.utils.activityContext
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.use
import javax.inject.Inject

@BindingMethods(
        BindingMethod(type = LoadingButton::class, attribute = "loading", method = "setLoading")
)
class LoadingButton : GATagButtonView {

    constructor(context: Context) : super(context) {
        init(context, null, 0)
    }

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs, R.attr.progressButtonStyle) {
        init(context, attrs, R.attr.progressButtonStyle)
    }

    constructor(context: Context, attrs: AttributeSet, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        init(context, attrs, defStyleAttr)
    }

    private enum class State {
        PROGRESS, IDLE, STOPPED
    }

    private var state = IDLE
    private var spinnerDrawable: LoadingSpinnerDrawable? = null
    private var idleViewWidth: Int = 0
    private var idleViewHeight: Int = 0

    private val params = Params()

    private fun init(context: Context, attrs: AttributeSet?, defStyleAttr: Int) {
        attrs?.let {
            context.obtainStyledAttributes(attrs, R.styleable.LoadingButton, defStyleAttr, 0).use {
                params.spinningBarWidth = getDimension(R.styleable.LoadingButton_itm_spinner_width, 10f)
                params.spinningBarColor = getColor(R.styleable.LoadingButton_itm_spinner_color, context.getColorCompat(R.color.white))
                params.paddingProgress = getDimension(R.styleable.LoadingButton_itm_spinner_padding, 0f)
            }
            context
        }
        params.wording = this.wording.toString()
        params.drawables = this.compoundDrawables
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (state == PROGRESS) drawIndeterminateProgress(canvas)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        if (state == PROGRESS && idleViewWidth > 0 && idleViewHeight > 0) {
            setMeasuredDimension(idleViewWidth, idleViewHeight)
        } else {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        }
    }

    private fun drawIndeterminateProgress(canvas: Canvas) {
        if (spinnerDrawable == null || !spinnerDrawable!!.isRunning) {
            spinnerDrawable = LoadingSpinnerDrawable(this,
                                                     params.spinningBarWidth,
                                                     params.spinningBarColor).apply {

                val offset = (width - height) / 2

                val left = offset + params.paddingProgress.toInt()
                val right = width - offset - params.paddingProgress.toInt()
                val bottom = height - params.paddingProgress.toInt()
                val top = params.paddingProgress.toInt()

                setBounds(left, top, right, bottom)
                callback = this@LoadingButton
                start()
            }
        } else {
            spinnerDrawable!!.draw(canvas)
        }
    }

    fun stopAnimation() {
        if (state == PROGRESS) {
            state = STOPPED
            spinnerDrawable?.stop()
        }
    }

    fun revertAnimation() {
        if (state == IDLE) return
        state = IDLE

        if (spinnerDrawable != null && spinnerDrawable!!.isRunning) {
            stopAnimation()
        }
        wording = params.wording
        params.drawables?.let { setCompoundDrawablesWithIntrinsicBounds(it[0], it[1], it[2], it[3]) }
        isClickable = true
    }

    private fun catchParams() {
        params.wording = wording
        params.drawables = compoundDrawables
    }

    fun startAnimation() {
        catchParams()
        if (state != State.IDLE) return
        idleViewHeight = measuredHeight
        idleViewWidth = measuredWidth
        state = State.PROGRESS
        setCompoundDrawables(null, null, null, null)
        wording = null
        isClickable = false
        invalidate()
    }


    fun dispose() {
        spinnerDrawable?.dispose()
    }

    private inner class Params {
        var spinningBarWidth: Float = 0f
        var spinningBarColor: Int = 0
        var paddingProgress: Float = 0f
        var wording: CharSequence? = null
        var drawables: Array<Drawable>? = null
    }

    /* *********************************************
     * Databinding
     * *********************************************/
    fun setLoading(newValue: Boolean) {
        when {
            newValue && state != State.PROGRESS -> startAnimation()
            !newValue && state == State.PROGRESS -> revertAnimation()
            // other cases correspond to setLoading(true) when already in_progress, and setLoading(false) when IDLE/STOPPED
        }
    }

}

