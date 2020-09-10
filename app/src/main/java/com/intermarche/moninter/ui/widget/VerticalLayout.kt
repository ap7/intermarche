package com.intermarche.moninter.ui.widget

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.view.View
import android.view.ViewParent
import android.widget.FrameLayout
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@SuppressLint("ViewConstructor")
class VerticalLayout(context: Context, var startPercentX: Float = 100.0f, var startPercentY: Float = 15.0f) : FrameLayout(context) {
    private var isSetup: Boolean = false
    private var isRotationChanged: Boolean = false


    //Add the view to the window.
    val params = LayoutParams(
            LayoutParams.WRAP_CONTENT,
            LayoutParams.WRAP_CONTENT)

    init {
        setWillNotDraw(false)
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        if (!isSetup) {
            parent?.let {
                post {
                    updatePosition(it)
                }
            }
        }
    }

    private fun updatePosition(parent: ViewParent) {
        if (parent is FrameLayout) {
            params.leftMargin = ((parent.width - width) * (startPercentX / 100)).toInt()
            params.topMargin = ((parent.height - height) * (startPercentY / 100)).toInt()
            parent.updateViewLayout(this@VerticalLayout, params)
            isSetup = true
        }
    }

    private fun updateRotation(){
        if (!isRotationChanged && childCount == 1 && getChildAt(0).height != 0 && getChildAt(0).width != 0) {
            val child = getChildAt(0)

            child.layoutParams?.let {
                (it as LayoutParams).run {
                    height = child.height
                    width = child.width
                    leftMargin = (child.height - width) / 2
                    topMargin = (child.width - height) / 2
                }
            }
            params.width = child.height
            params.height = child.width
            isSetup = false
            requestLayout()
            isRotationChanged = true
        }
    }


    override fun onDraw(canvas: Canvas?) {
        super.onDraw(canvas)
        updateRotation()
    }

    override fun addView(child: View?) {
        child?.rotation = -90F
        super.addView(child)
    }
}