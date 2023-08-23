package com.intermarche.moninter.ui.widget

import android.content.Context
import android.content.res.TypedArray
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Paint.Style
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import com.intermarche.moninter.R
import kotlin.math.max
import kotlin.math.min

class CircularProgressBar @JvmOverloads constructor(
    context: Context,
    attributeSet: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0,
) : View(context, attributeSet, defStyleAttr) {

    /* *********************************************
     * Exposed
     * *********************************************/

    var progress: Int = 0
        set(value) {
            field = value
            invalidate()
        }

    var max: Int = 100
        set(value) {
            field = value
            invalidate()
        }

    /* *********************************************
     * Init
     * *********************************************/
    private val bgColor: Int
    private val progressColor: Int
    private val progressBgColor: Int
    private val bgLineWidth: Float
    private val lineWidth: Float

    init {
        val attrs = attributeSet?.let {
            context.theme.obtainStyledAttributes(
                it,
                R.styleable.CircularProgressBar,
                defStyleAttr,
                defStyleRes,
            )
        }

        bgColor = attrs.getColor(R.styleable.CircularProgressBar_bgColor, Color.LTGRAY)
        progressColor = attrs.getColor(R.styleable.CircularProgressBar_progressColor, Color.BLACK)
        progressBgColor =
            attrs.getColor(R.styleable.CircularProgressBar_progressBgColor, Color.GRAY)

        bgLineWidth = attrs.getDimen(R.styleable.CircularProgressBar_bgLineWidth, 1f)
        lineWidth = attrs.getDimen(R.styleable.CircularProgressBar_lineWidth, 1f)

        attrs?.recycle()

        if (isInEditMode) {
            progress = 75
            max = 100
        }
    }

    /* *********************************************
     * Internal
     * *********************************************/
    private val bgPaint by lazy {
        Paint().apply {
            color = bgColor
            style = Style.FILL
        }
    }

    private val progressPaint by lazy {
        Paint().apply {
            color = progressColor
            style = Style.STROKE
            strokeWidth = lineWidth
            isDither = true
            isAntiAlias = true
        }
    }

    private val progressBgPaint by lazy {
        Paint().apply {
            color = progressBgColor
            style = Style.STROKE
            strokeWidth = bgLineWidth
            isDither = true
            isAntiAlias = true
        }
    }

    private val rectF = RectF()

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val height = View.getDefaultSize(suggestedMinimumHeight, heightMeasureSpec)
        val width = View.getDefaultSize(suggestedMinimumWidth, widthMeasureSpec)
        val min = min(width, height)
        setMeasuredDimension(min, min)
        val highStroke = max(lineWidth, bgLineWidth)
        rectF.set(
            0 + highStroke / 2,
            0 + highStroke / 2,
            min - highStroke / 2,
            min - highStroke / 2,
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val sweepAngle = (progress * 360f) / max

        canvas.drawOval(rectF, bgPaint) // Background
        canvas.drawOval(rectF, progressBgPaint) // Background line
        canvas.drawArc(rectF, 90f, sweepAngle, false, progressPaint)
    }
}

private fun TypedArray?.getColor(styleRes: Int, defaultColor: Int): Int =
    this?.getColor(styleRes, defaultColor) ?: defaultColor

private fun TypedArray?.getDimen(styleRes: Int, defaultSize: Float): Float =
    this?.getDimension(styleRes, defaultSize) ?: defaultSize
