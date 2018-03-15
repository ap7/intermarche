package com.intermarche.moninter.ui.cart

import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show

class NoEcommerceCartView(view: View, onCallToActionClick: () -> Unit) {

    private val views = ids.map { view.findViewById<View>(it) }

    init {
        val noEcommerceActionView = view.findViewById<TextView>(R.id.no_ecommerce_action)
        noEcommerceActionView.setOnClickListener { onCallToActionClick() }
    }

    fun hide() {
        views.forEach { it.hide(animated = true) }
    }

    fun show() {
        views.forEach { it.show(animated = true) }
    }
}

private val ids = arrayOf(R.id.no_ecommerce_image, R.id.no_ecommerce_title, R.id.no_ecommerce_message, R.id.no_ecommerce_action)
