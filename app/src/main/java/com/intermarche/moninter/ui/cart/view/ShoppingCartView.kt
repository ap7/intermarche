package com.intermarche.moninter.ui.cart.view

import com.intermarche.moninter.ui.cart.UiCartItem
import com.intermarche.moninter.ui.cart.UiUniverse
import com.intermarche.moninter.ui.cart.view.ShoppingCartView.State.EMPTY
import com.intermarche.moninter.ui.cart.view.ShoppingCartView.State.FILLED
import com.intermarche.moninter.ui.cart.view.ShoppingCartView.State.NO_ECOMMERCE
import com.intermarche.moninter.ui.cart.view.ShoppingCartView.State.UNDEFINED
import com.intermarche.moninter.ui.shared.views.FooterCartView

class ShoppingCartView(private val filledView: FilledCartView,
                       private val emptyView: EmptyCartView,
                       private val noEcommerceView: NoEcommerceCartView,
                       private val footerView: FooterCartView,
                       private val onStateChange: (State) -> Unit) {

    var state = UNDEFINED

    fun setData(price: String,
                count: String,
                items: Collection<UiCartItem>,
                universes: List<UiUniverse>,
                eCommerceAvailable: Boolean) {
        updateViews(price, count, items, universes, eCommerceAvailable)
    }

    private fun updateViews(price: String,
                            count: String,
                            items: Collection<UiCartItem>,
                            universes: List<UiUniverse>,
                            eCommerceAvailable: Boolean) {

        if (!eCommerceAvailable) changeState(NO_ECOMMERCE)
        else if (items.isEmpty()) changeState(EMPTY)
        else changeState(FILLED)

        when (state) {
            NO_ECOMMERCE -> showNoEcommerce()
            EMPTY -> showEmptyState()
            FILLED -> showShoppingCartContent()
            UNDEFINED -> Unit
        }

        filledView.setData(items, universes)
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