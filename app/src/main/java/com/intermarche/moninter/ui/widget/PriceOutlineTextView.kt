package com.intermarche.moninter.ui.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.content.res.ResourcesCompat
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.countryLocale
import java.text.DecimalFormatSymbols

class PriceOutlineTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : AppCompatTextView(context, attrs, defStyleAttr) {

    var intPartPaint = Paint()
    var decimalPartPaint = Paint()
    var bounds = Rect()
    var text = ""
    var intPrice = ""
    var decimalPrice = ""
    val strokeWidth = context.resources.getDimensionPixelSize(R.dimen.cart_price_stroke).toFloat()
    var realLineHeight = 0f
    var split = listOf<String>()
    val separator = DecimalFormatSymbols(countryLocale).decimalSeparator

    override fun onDraw(canvas: Canvas?) {
        text = getText().toString()
        split = text.split(separator)
        intPrice = split[0]
        if (split.size > 1) decimalPrice = separator + split[1]
        realLineHeight = lineHeight + strokeWidth * 2f

        // init paint variables to current text paint in order to retrieve the current text style
        intPartPaint.set(paint)
        decimalPartPaint.set(paint)

        // int part: stroke
        intPartPaint.textSize =
            this.textSize * ResourcesCompat.getFloat(context.resources, R.dimen.price_proportion)
        intPartPaint.style = Paint.Style.STROKE
        intPartPaint.strokeJoin = Paint.Join.ROUND
        intPartPaint.strokeWidth = strokeWidth
        intPartPaint.color = Color.WHITE
        canvas?.drawText(intPrice, strokeWidth, realLineHeight, intPartPaint)

        // int part: fill
        intPartPaint.style = Paint.Style.FILL
        intPartPaint.color = this.currentTextColor
        canvas?.drawText(intPrice, strokeWidth, realLineHeight, intPartPaint)

        // get current text bounds to display the decimal right after the int part
        intPartPaint.getTextBounds(text, 0, intPrice.length, bounds)

        // decimal part: fill only
        decimalPartPaint.style = Paint.Style.FILL
        decimalPartPaint.color = this.currentTextColor
        canvas?.drawText(
            decimalPrice,
            bounds.width().toFloat() + strokeWidth,
            realLineHeight,
            decimalPartPaint,
        )
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)

        val additionalWidth = strokeWidth.toInt()
        val width = measuredWidth
        val height = measuredHeight

        setMeasuredDimension(width + additionalWidth, height)
    }
}
