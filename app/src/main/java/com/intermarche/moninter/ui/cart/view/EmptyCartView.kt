package com.intermarche.moninter.ui.cart.view

import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show

class EmptyCartView(view: View, onFavouriteProductsAction: () -> Unit) {

    private val actionView = view.findViewById<View>(R.id.empty_action).apply { setOnClickListener { onFavouriteProductsAction() } }
    private val view = view.findViewById<View>(R.id.empty_layout)

    fun hide() {
        view.go(animated = true)
    }

    fun show() {
        view.show(animated = true)
    }
}
