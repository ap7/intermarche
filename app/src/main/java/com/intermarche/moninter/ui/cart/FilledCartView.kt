package com.intermarche.moninter.ui.cart

import android.view.View

class FilledCartView(private val view: View) {

    fun hide() {
        view.visibility = View.INVISIBLE
    }

    fun show() {
        view.visibility = View.VISIBLE
    }
}
