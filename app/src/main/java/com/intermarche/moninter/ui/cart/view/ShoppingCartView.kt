package com.intermarche.moninter.ui.cart.view

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.cart.ShoppingCartAnimationsViewModel
import com.intermarche.moninter.ui.cart.UiCart
import com.intermarche.moninter.ui.cart.UiCartBenefits
import com.intermarche.moninter.ui.cart.view.BaseShoppingCartView.State.EMPTY
import com.intermarche.moninter.ui.cart.view.BaseShoppingCartView.State.FILLED
import com.intermarche.moninter.ui.cart.view.BaseShoppingCartView.State.NO_ECOMMERCE
import com.intermarche.moninter.ui.cart.view.BaseShoppingCartView.State.UNDEFINED
import com.intermarche.moninter.ui.shared.views.FooterCartView

class ShoppingCartView(private val filledView: FilledCartView,
                       private val emptyView: EmptyCartView,
                       private val noEcommerceView: NoEcommerceCartView,
                       private val footerView: FooterCartView,
                       private val onStateChange: (State) -> Unit) : BaseShoppingCartView() {


    fun setData(shoppingCart: UiCart,
                universes: List<ProductCategory>,
                eCommerceAvailable: Boolean,
                uiBenefit: UiCartBenefits?,
                animations: ShoppingCartAnimationsViewModel?,
                totalPrice: String,
                isAlcoholPresent: Boolean = false) {
        updateViews(shoppingCart, universes, eCommerceAvailable, uiBenefit, animations, totalPrice, isAlcoholPresent)
    }

    private fun updateViews(shoppingCart: UiCart,
                            universes: List<ProductCategory>,
                            eCommerceAvailable: Boolean,
                            uiBenefit: UiCartBenefits?,
                            animations: ShoppingCartAnimationsViewModel?,
                            totalPrice: String,
                            isAlcoholPresent: Boolean) {

        if (!eCommerceAvailable) changeState(NO_ECOMMERCE)
        else if (shoppingCart.items.isEmpty()) changeState(EMPTY)
        else changeState(FILLED)

        when (state) {
            NO_ECOMMERCE -> showNoEcommerce()
            EMPTY -> showEmptyState()
            FILLED -> showShoppingCartContent()
            UNDEFINED -> Unit
        }

        filledView.setData(shoppingCart, universes, uiBenefit, animations, isAlcoholPresent)
        footerView.update(totalPrice, shoppingCart.itemCount)
    }

    override fun showShoppingCartContent() {
        emptyView.hide()
        noEcommerceView.hide()
        filledView.show()
        footerView.show()
    }

    override fun showEmptyState() {
        noEcommerceView.hide()
        emptyView.show()
        filledView.hide()
        footerView.hide()
    }

    override fun showNoEcommerce() {
        noEcommerceView.show()
        emptyView.hide()
        filledView.hide()
        footerView.hide()
    }

    override fun changeState(newState: State) {
        if (newState != state) {
            state = newState
            onStateChange(state)
        }
    }

    override fun startLoading() {
        footerView.startLoading()
    }

    override fun stopLoading() {
        footerView.stopLoading()
    }

    override fun scrollToProduct(ean13: String) {
        filledView.scrollToProduct(ean13)
    }

    override fun onRecommendationSet() {
        footerView.setButtonText(R.string.cart_recommendation_cta)
    }

    override fun onRecommendationUnSet() {
        footerView.setButtonText(R.string.validate)
    }
}