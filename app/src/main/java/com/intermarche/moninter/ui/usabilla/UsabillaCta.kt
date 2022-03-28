package com.intermarche.moninter.ui.usabilla

import android.view.View

interface UsabillaCta {
    fun show()
    fun hide()
    fun setOnClickListener(listener: (View) -> Unit)
}
