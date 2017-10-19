package com.intermarche.moninter.ui.cart

import android.view.View
import com.intermarche.moninter.R

class EmptyCartView(view: View, onFavouriteProductsAction: () -> Unit) {

    private val view = view.findViewById<View>(R.id.empty_view)

    init {
        view.findViewById<View>(R.id.empty_action).setOnClickListener { onFavouriteProductsAction() }
    }

    fun hide() {
        view.visibility = View.INVISIBLE
    }

    fun show() {
        view.visibility = View.VISIBLE
    }
}
