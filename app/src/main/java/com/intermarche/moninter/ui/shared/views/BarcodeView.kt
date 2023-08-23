package com.intermarche.moninter.ui.shared.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Paint.Style
import android.util.AttributeSet
import android.widget.ImageView
import com.google.zxing.oned.Code128Writer
import com.google.zxing.oned.EAN13Writer
import com.google.zxing.oned.EAN8Writer

/**
 * A view that can display a barcode (linear), based on ZXing, and optimized for Android with simple canvas.drawRect()
 */
class BarcodeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : ImageView(context, attrs, defStyleAttr) {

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

    var ean: String? = null
        set(value) {
            field = value
            value?.let {
                if (it.isNotEmpty()) {
                    if (it.length == 13) {
                        booleanArrayRepresentation =
                            it.loadEan13()
                    } else if (it.length == 8) {
                        booleanArrayRepresentation =
                            it.loadEan8()
                    }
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

    private fun String.loadBarcode(): BooleanArray? {
        return try {
            Code128Writer().encode(this)
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    private fun String.loadEan13(): BooleanArray? {
        return try {
            EAN13Writer().encode(this)
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    private fun String.loadEan8(): BooleanArray? {
        return try {
            EAN8Writer().encode(this)
        } catch (e: IllegalArgumentException) {
            null
        }
    }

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
