package com.intermarche.moninter.ui.cart

class ShoppingCartView(private val filledView: FilledCartView,
                       private val emptyView: EmptyCartView) {

    fun setData(items: Collection<UiCartItem>) {
        updateViews(items)
    }

    private fun updateViews(items: Collection<UiCartItem>) {
        if (items.isEmpty()) {
            emptyView.show()
            filledView.hide()
        } else {
            emptyView.hide()
            filledView.show()
        }
        filledView.setData(items)
    }
}