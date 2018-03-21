package com.intermarche.moninter.ui.cart

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show

class NoEcommerceCartView(view: View, onCallToActionClick: () -> Unit) {

    private val view = view.findViewById<View>(R.id.no_ecommerce_layout)

    init {
        val noEcommerceActionView = view.findViewById<TextView>(R.id.no_ecommerce_action)
        noEcommerceActionView.setOnClickListener { onCallToActionClick() }
        hide()
    }

    fun hide() {
        view.go(animated = true)
    }

    fun show() {
        view.show(animated = true)
    }
}
