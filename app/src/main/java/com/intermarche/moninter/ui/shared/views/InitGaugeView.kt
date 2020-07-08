package com.intermarche.moninter.ui.shared.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.databinding.BindingAdapter
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.dpToPx

class InitGaugeView(context: Context, attrs: AttributeSet) : View(context, attrs) {

    private var shapes = mutableListOf<GradientDrawable>()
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
                R.styleable.InitGaugeView,
                0, 0).apply {

            try {
                score = getFloat(R.styleable.InitGaugeView_score, -1.0F)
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
                this.setColor(ContextCompat.getColor(context, color))
            })

        }
        numberOfBars = shapes.size

        invalidate()

    }

    private val spaceBetweenBars = context.dpToPx(1F)
    private val radiusBar = context.dpToPx(3F)
    private val heightBar = context.dpToPx(6F)
    private val widthTriangle = context.dpToPx(10F)


    private fun getStartOfBar(index: Int, width: Int) = index * (getWidthBar(width) + spaceBetweenBars) + (widthTriangle / 2)
    private fun getEndOfBar(index: Int, width: Int) = (index + 1) * getWidthBar(width) + (index * spaceBetweenBars) + (widthTriangle / 2)
    private fun getWidthBar(width: Int): Float {
        return (width.toFloat() - widthTriangle - ((numberOfBars - 1) * spaceBetweenBars)) / numberOfBars
    }

    override fun onDraw(canvas: Canvas?) {
        super.onDraw(canvas)
        canvas?.let {
            if (shapes.isNotEmpty()) {
                shapes.forEachIndexed { index, shape ->
                    shape.setBounds(
                            getStartOfBar(index, width).toInt(),
                            0,
                            getEndOfBar(index, width).toInt(),
                            heightBar.toInt()
                    )
                    shape.draw(canvas)
                    if (index in 0 until (shapes.size - 1)) {
                        canvas.drawRect(
                                getEndOfBar(index, width),
                                0F,
                                getEndOfBar(index, width) + spaceBetweenBars,
                                heightBar,
                                paintSeparator
                        )
                    }
                }

                if (score in 0.0..1.0) {
                    ResourcesCompat.getDrawable(context.resources, R.drawable.ic_triangle_score_init, null)?.apply {
                        setBounds(
                                0,
                                (height.toFloat() - context.dpToPx(10F)).toInt(),
                                widthTriangle.toInt(),
                                height
                        )
                        canvas.translate(
                                (width - widthTriangle) * score,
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
fun setBarsColors(initGaugeView: InitGaugeView, colors: IntArray?) {
    if (colors != null) initGaugeView.setColors(colors)

}

