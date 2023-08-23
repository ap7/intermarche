package com.intermarche.moninter.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff.Mode.CLEAR
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.R.styleable

class ViewPort : FrameLayout {

    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0) {
        setup(context, attrs)
    }

    constructor(context: Context, attrs: AttributeSet?, defStyle: Int) : super(
        context,
        attrs,
        defStyle,
    ) {
        setup(context, attrs)
    }

    private lateinit var portContainer: FrameLayout
    private lateinit var portRect: RectF
    private lateinit var eraserPaint: Paint
    private var isMeasured = false

    fun setup(context: Context, attrs: AttributeSet?) {
        val typedArray = context.obtainStyledAttributes(attrs, styleable.ViewPort)
        val portMargins = typedArray.getDimensionPixelSize(R.styleable.ViewPort_port_margins, 0)
        val portHeight = typedArray.getDimensionPixelSize(R.styleable.ViewPort_port_height, 0)
        typedArray.recycle()

        eraserPaint = Paint()
        eraserPaint.isAntiAlias = true
        eraserPaint.xfermode = PorterDuffXfermode(CLEAR)

        portContainer = FrameLayout(context).apply {
            this.layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, portHeight).apply {
                this.leftMargin = portMargins
                this.rightMargin = portMargins
                gravity = Gravity.CENTER
            }
        }
        addView(portContainer)
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        if (!isMeasured) {
            portRect = RectF(
                portContainer.left.toFloat(),
                portContainer.top.toFloat(),
                portContainer.right.toFloat(),
                portContainer.bottom.toFloat(),
            )
            isMeasured = true
        }
    }

    override fun addView(child: View?, index: Int, params: android.view.ViewGroup.LayoutParams?) {
        if (child == portContainer) {
            super.addView(child, index, params)
        } else {
            portContainer.addView(child, index, params)
        }
    }

    override fun shouldDelayChildPressedState(): Boolean {
        return false
    }

    override fun onDraw(canvas: Canvas?) {
        super.onDraw(canvas)
        canvas?.drawRect(portRect, eraserPaint)
    }
}
