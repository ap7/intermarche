package com.intermarche.moninter.ui.shared.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.util.AttributeSet
import android.view.View
import androidx.core.content.res.ResourcesCompat
import androidx.databinding.BindingAdapter
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.convertDpToPixel
import com.intermarche.moninter.utils.dpToPx

class InnitGaugeView(context: Context, attrs: AttributeSet) : View(context, attrs) {

    private var shapes = mutableListOf<GradientDrawable>()
    private var indicatorColor: Int? = null
    private val paintSeparator = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }
    var score = -1F
        set(value) {
            field = if (score > 1.0F) 1.0F else value
            invalidate()
        }


    init {
        context.theme.obtainStyledAttributes(
                attrs,
                R.styleable.InnitGaugeView,
                0, 0).apply {

            try {
                score = getFloat(R.styleable.InnitGaugeView_score, -1.0F)
            } finally {
                recycle()
            }
        }
    }


    private var numberOfBars = shapes.size

    fun setColors(colors: IntArray) {
        shapes.clear()
        colors.filterIndexed { index, color ->
            shapes.add(GradientDrawable().apply {
                this.shape = GradientDrawable.RECTANGLE
                this.cornerRadii = floatArrayOf(
                        if (index == 0) radiusBar else 0F,
                        if (index == 0) radiusBar else 0F,
                        if (index == (colors.size - 1)) radiusBar else 0F,
                        if (index == (colors.size - 1)) radiusBar else 0F,
                        if (index == (colors.size - 1)) radiusBar else 0F,
                        if (index == (colors.size - 1)) radiusBar else 0F,
                        if (index == 0) radiusBar else 0F,
                        if (index == 0) radiusBar else 0F
                )
                this.setColor(color)
            })

        }
        numberOfBars = shapes.size

        invalidate()

    }

    fun setIndicatorColor(color: Int) {
        indicatorColor = color
        invalidate()
    }

    private val spaceBetweenBars = context.dpToPx(1F)
    private val radiusBar = context.dpToPx(3F)
    private val heightBar = context.dpToPx(6F)
    private val widthIndicator = context.dpToPx(8F)
    private val topBar = context.convertDpToPixel(8)


    private fun getStartOfBar(index: Int, width: Int) = index * (getWidthBar(width) + spaceBetweenBars) + (widthIndicator / 2)
    private fun getEndOfBar(index: Int, width: Int) = (index + 1) * getWidthBar(width) + (index * spaceBetweenBars) + (widthIndicator / 2)
    private fun getWidthBar(width: Int): Float {
        return (width.toFloat() - widthIndicator - ((numberOfBars - 1) * spaceBetweenBars)) / numberOfBars
    }

    override fun onDraw(canvas: Canvas?) {
        super.onDraw(canvas)
        canvas?.let {
            ResourcesCompat.getDrawable(context.resources, R.drawable.innit_gauge_background, null)?.apply {
                setBounds(0, context.convertDpToPixel(2), width, height - context.convertDpToPixel(2))
                draw(canvas)
            }
            if (shapes.isNotEmpty()) {
                shapes.forEachIndexed { index, shape ->
                    shape.setBounds(
                            getStartOfBar(index, width).toInt(),
                            topBar,
                            getEndOfBar(index, width).toInt(),
                            topBar + heightBar.toInt()
                    )
                    shape.draw(canvas)
                    if (index in 0 until (shapes.size - 1)) {
                        canvas.drawRect(
                                getEndOfBar(index, width),
                                topBar.toFloat(),
                                getEndOfBar(index, width) + spaceBetweenBars,
                                topBar + heightBar,
                                paintSeparator
                        )
                    }
                }

                if (score in 0.0..1.0) {
                    (ResourcesCompat.getDrawable(context.resources, R.drawable.innit_gauge_indicator, null) as? LayerDrawable)?.apply {
                        indicatorColor?.let {
                            (this.findDrawableByLayerId(R.id.init_indicator_color) as? GradientDrawable)?.setColor(it)
                        }
                        setBounds(
                                0,
                                0,
                                widthIndicator.toInt(),
                                height
                        )
                        elevation=context.dpToPx(4F)
                        canvas.translate(
                                (width - widthIndicator) * score,
                                0F
                        )
                        draw(canvas)
                    }
                }
            }
        }
    }

}

@BindingAdapter("colors")
fun setBarsColors(innitGaugeView: InnitGaugeView, colors: IntArray?) {
    if (colors != null) innitGaugeView.setColors(colors)

}

@BindingAdapter("indicatorColor")
fun setIndicatorColor(innitGaugeView: InnitGaugeView, color: Int?) {
    if (color != null) innitGaugeView.setIndicatorColor(color)
}

