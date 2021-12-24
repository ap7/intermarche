package com.intermarche.moninter.ui.shared.views

import android.view.MotionEvent
import android.view.View
import android.widget.TextView

fun TextView.getDrawableRightOnTouchListener(onDrawableClick: () -> Unit): View.OnTouchListener {
    return View.OnTouchListener { _, event ->
        if (event.action == MotionEvent.ACTION_UP) {
            if (event.rawX >= this.right - this.compoundDrawables[2].bounds.width()) {
                onDrawableClick()
                return@OnTouchListener true
            }
        }
        false
    }
}
