package com.intermarche.moninter.ui.cart

import android.app.Activity
import com.intermarche.moninter.utils.intentFor

class ShoppingCartView(private val filledView: FilledCartView,
                       private val emptyView: EmptyCartView) {

    fun setData(items: Collection<UiCartItem>) {
        updateViews(items.isEmpty())
    }

    private fun updateViews(cartIsEmpty: Boolean) {
        if (cartIsEmpty) {
            emptyView.show()
            filledView.hide()
        } else {
            emptyView.hide()
            filledView.show()
        }
    }

    companion object {
        fun createIntent(source: Activity) = source.intentFor<ShoppingCartActivity>()
    }
}