package com.intermarche.moninter.ui.shared.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.View
import androidx.core.content.res.ResourcesCompat
import androidx.databinding.BindingAdapter
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.convertDpToPixel
import com.intermarche.moninter.utils.dpToPx

class InnitGaugeView(context: Context, attrs: AttributeSet) : View(context, attrs) {

    private var shapes = mutableListOf<GradientDrawable>()
    private val paintSeparator = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }

    private var numberOfBars = shapes.size

    fun setColors(colors: IntArray) {
        shapes.clear()
        colors.filterIndexed { index, color ->
            shapes.add(
                GradientDrawable().apply {
                    this.shape = GradientDrawable.RECTANGLE
                    this.cornerRadii = floatArrayOf(
                        if (index == 0) radiusBar else 0F,
                        if (index == 0) radiusBar else 0F,
                        if (index == (colors.size - 1)) radiusBar else 0F,
                        if (index == (colors.size - 1)) radiusBar else 0F,
                        if (index == (colors.size - 1)) radiusBar else 0F,
                        if (index == (colors.size - 1)) radiusBar else 0F,
                        if (index == 0) radiusBar else 0F,
                        if (index == 0) radiusBar else 0F,
                    )
                    this.setColor(color)
                },
            )
        }
        numberOfBars = shapes.size

        invalidate()
    }

    private val spaceBetweenBars = context.dpToPx(1F)
    private val radiusBar = context.dpToPx(3F)
    private val heightBar = context.dpToPx(6F)
    private val widthIndicator = context.dpToPx(8F)
    private val topBar = context.convertDpToPixel(6)
    private fun getStartOfBar(index: Int, width: Int) =
        index * (getWidthBar(width) + spaceBetweenBars) + (widthIndicator / 2)

    private fun getEndOfBar(index: Int, width: Int) =
        (index + 1) * getWidthBar(width) + (index * spaceBetweenBars) + (widthIndicator / 2)

    private fun getWidthBar(width: Int): Float {
        return (width.toFloat() - widthIndicator - ((numberOfBars - 1) * spaceBetweenBars)) / numberOfBars
    }

    override fun onDraw(canvas: Canvas?) {
        super.onDraw(canvas)
        canvas?.let {
            ResourcesCompat.getDrawable(context.resources, R.drawable.innit_gauge_background, null)
                ?.apply {
                    setBounds(0, 0, width, height)
                    draw(canvas)
                }
            if (shapes.isNotEmpty()) {
                shapes.forEachIndexed { index, shape ->
                    shape.setBounds(
                        getStartOfBar(index, width).toInt(),
                        topBar,
                        getEndOfBar(index, width).toInt(),
                        topBar + heightBar.toInt(),
                    )
                    shape.draw(canvas)
                    if (index in 0 until (shapes.size - 1)) {
                        canvas.drawRect(
                            getEndOfBar(index, width),
                            topBar.toFloat(),
                            getEndOfBar(index, width) + spaceBetweenBars,
                            topBar + heightBar,
                            paintSeparator,
                        )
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
