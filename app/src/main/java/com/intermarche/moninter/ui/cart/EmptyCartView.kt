package com.intermarche.moninter.ui.cart

import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show

class EmptyCartView(view: View, onFavouriteProductsAction: () -> Unit) {

    private val view = view.findViewById<View>(R.id.empty_view)

    init {
        view.findViewById<View>(R.id.empty_action).setOnClickListener { onFavouriteProductsAction() }
    }

    fun hide() {
        view.hide(animated = true)
    }

    fun show() {
        view.show(animated = true)
    }
}
