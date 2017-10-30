package com.intermarche.moninter.ui.cart

import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show

class EmptyCartView(view: View, onFavouriteProductsAction: () -> Unit) {

    private val actionView = view.findViewById<View>(R.id.empty_action).apply { setOnClickListener { onFavouriteProductsAction() } }
    private val views = ids.map { view.findViewById<View>(it) }

    fun hide() {
        views.forEach { it.hide(animated = true) }
    }

    fun show() {
        views.forEach { it.show(animated = true) }
    }
}

private val ids = arrayOf(R.id.empty_image, R.id.empty_title, R.id.empty_message, R.id.empty_message, R.id.empty_action)
