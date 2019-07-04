package com.intermarche.moninter.ui.cart.view

import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.cart.ShoppingCartAnimationsViewModel
import com.intermarche.moninter.ui.cart.UiCart
import com.intermarche.moninter.ui.cart.UiCartBenefits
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

    fun setData(shoppingCart: UiCart,
                universes: List<ProductCategory>,
                eCommerceAvailable: Boolean,
                uiBenefit: UiCartBenefits?,
                animations: ShoppingCartAnimationsViewModel?,
                totalPrice : String) {
        updateViews(shoppingCart, universes, eCommerceAvailable, uiBenefit, animations, totalPrice)
    }

    private fun updateViews(shoppingCart: UiCart,
                            universes: List<ProductCategory>,
                            eCommerceAvailable: Boolean,
                            uiBenefit: UiCartBenefits?,
                            animations: ShoppingCartAnimationsViewModel?,
                            totalPrice : String) {
        emptyView.hide()
        noEcommerceView.hide()

        if (!eCommerceAvailable) changeState(NO_ECOMMERCE)
        else if (shoppingCart.items.isEmpty()) changeState(EMPTY)
        else changeState(FILLED)

        when (state) {
            NO_ECOMMERCE -> showNoEcommerce()
            EMPTY -> showEmptyState()
            FILLED -> showShoppingCartContent()
            UNDEFINED -> Unit
        }

        filledView.setData(shoppingCart, universes, uiBenefit, animations)
        footerView.update(totalPrice, shoppingCart.itemCount)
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

    fun scrollToProduct(ean13: String) {
        filledView.scrollToProduct(ean13)
    }

    enum class State { UNDEFINED, NO_ECOMMERCE, EMPTY, FILLED }
}