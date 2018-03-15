package com.intermarche.moninter.ui.cart

import com.intermarche.moninter.ui.cart.ShoppingCartView.State.EMPTY
import com.intermarche.moninter.ui.cart.ShoppingCartView.State.FILLED
import com.intermarche.moninter.ui.shared.views.FooterCartView

class ShoppingCartView(private val filledView: FilledCartView,
                       private val emptyView: EmptyCartView,
                       private val noEcommerceView: NoEcommerceCartView,
                       private val footerView: FooterCartView,
                       private val onStateChange: (State) -> Unit) {

    var state = State.UNDEFINED

    fun setData(price: String, count: String, items: Collection<UiCartItem>, eCommerceAvailable: Boolean) {
        updateViews(price, count, items, eCommerceAvailable)
    }

    private fun updateViews(price: String, count: String, items: Collection<UiCartItem>, eCommerceAvailable: Boolean) {
        if (items.isEmpty()) {
            if (eCommerceAvailable) {
                emptyView.show()
                noEcommerceView.hide()
            }
            else {
                emptyView.hide()
                noEcommerceView.show()
            }
            filledView.hide()
            footerView.hide()
            changeState(EMPTY)
        } else {
            emptyView.hide()
            noEcommerceView.hide()
            filledView.show()
            footerView.show()
            changeState(FILLED)
        }
        filledView.setData(items)
        footerView.update(price, count)
    }

    private fun changeState(newState: State) {
        if (newState != state) {
            state = newState
            onStateChange(state)
        }
    }

    fun startLoading() {
        footerView.startLoading()
    }

    fun stopLoading() {
        footerView.stopLoading()
    }

    enum class State { UNDEFINED, EMPTY, FILLED }
}