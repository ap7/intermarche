package com.intermarche.moninter.ui.cart

import com.intermarche.moninter.ui.cart.ShoppingCartView.State.EMPTY
import com.intermarche.moninter.ui.cart.ShoppingCartView.State.FILLED
import com.intermarche.moninter.ui.cart.ShoppingCartView.State.NO_ECOMMERCE
import com.intermarche.moninter.ui.cart.ShoppingCartView.State.UNDEFINED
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

        if (!eCommerceAvailable) changeState(NO_ECOMMERCE)
        else if (items.isEmpty()) changeState(EMPTY)
        else changeState(FILLED)

        when (state) {
            NO_ECOMMERCE -> showNoEcommerce()
            EMPTY -> showEmptyState()
            FILLED -> showShoppingCartContent()
            UNDEFINED -> {}
        }

        filledView.setData(items)
        footerView.update(price, count)
    }

    private fun showShoppingCartContent() {
        emptyView.hide()
        noEcommerceView.hide()
        filledView.show()
        footerView.show()
    }

    private fun showEmptyState() {
        noEcommerceView.hide()
        emptyView.show()
        filledView.hide()
        footerView.hide()
    }

    private fun showNoEcommerce() {
        noEcommerceView.show()
        emptyView.hide()
        filledView.hide()
        footerView.hide()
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

    enum class State { UNDEFINED, NO_ECOMMERCE, EMPTY, FILLED }
}