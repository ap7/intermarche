package com.intermarche.moninter.ui.shared.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Paint.Style
import android.util.AttributeSet
import android.widget.ImageView
import com.google.zxing.oned.CodaBarWriter
import com.google.zxing.oned.Code128Writer

/**
 * A view that can display a barcode (linear), based on ZXing, and optimized for Android with simple canvas.drawRect()
 */
class BarcodeView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0) : ImageView(context, attrs, defStyleAttr) {

    var code: String? = null
        set(value) {
            field = value
            value?.let {
                if (it.isNotEmpty()) {
                    booleanArrayRepresentation = it.loadBarcode()
                    invalidate()
                }
            }
        }

    init {
        if (isInEditMode) {
            code = "3400912345621"
        }
    }

    private var booleanArrayRepresentation: BooleanArray? = null

    private fun String.loadBarcode() = Code128Writer().encode(this)

    private val paint = Paint().apply {
        color = Color.BLACK
        style = Style.FILL
        isAntiAlias = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val representation = booleanArrayRepresentation ?: return

        val width = measuredWidth - paddingLeft - paddingRight

        val remaining = width.rem(representation.size)
        val unitRectWidth = width / representation.size

        var currentX: Float = (remaining / 2).toFloat() + paddingLeft

        var currentStartX: Float? = null
        var currentEndX: Float? = null

        val topY = paddingTop.toFloat()
        val bottomY = measuredHeight.toFloat() - paddingBottom

        for (isShown in representation) {
            val endOfRect = currentX + unitRectWidth

            when {
                isShown && currentStartX != null -> currentEndX = endOfRect
                isShown && currentStartX == null -> {
                    currentStartX = currentX
                    currentEndX = endOfRect
                }
                !isShown && currentStartX != null && currentEndX != null -> {
                    canvas.drawRect(currentStartX, topY, currentEndX, bottomY, paint)
                    currentStartX = null
                    currentEndX = null
                }
            }
            currentX = endOfRect
        }

        if (currentStartX != null && currentEndX != null) {
            canvas.drawRect(currentStartX, topY, currentEndX, bottomY, paint)
        }

    }
}
