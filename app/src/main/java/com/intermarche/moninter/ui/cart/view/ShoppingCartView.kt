package com.intermarche.moninter.ui.cart.view

import android.view.View
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.cart.ShoppingCartAnimationsViewModel
import com.intermarche.moninter.ui.cart.UiCartBenefits
import com.intermarche.moninter.ui.cart.UiCartV2
import com.intermarche.moninter.ui.cart.view.BaseShoppingCartView.State.EMPTY
import com.intermarche.moninter.ui.cart.view.BaseShoppingCartView.State.FILLED
import com.intermarche.moninter.ui.cart.view.BaseShoppingCartView.State.NO_ECOMMERCE
import com.intermarche.moninter.ui.cart.view.BaseShoppingCartView.State.UNDEFINED
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show

class ShoppingCartView(
    private val filledView: FilledCartView,
    private val emptyView: EmptyCartView,
    private val noEcommerceView: NoEcommerceCartView,
    private val footerView: View,
    private val onStateChange: (State) -> Unit
) : BaseShoppingCartView() {

    fun setData(
        eCommerceAvailable: Boolean,
        isAlcoholPresent: Boolean,
        shoppingCartViewData: List<SellerCartViewData>
    ) {
        updateViews(eCommerceAvailable, isAlcoholPresent, shoppingCartViewData)
    }

    private fun updateViews(
        eCommerceAvailable: Boolean,
        isAlcoholPresent: Boolean,
        sellerCartDataList: List<SellerCartViewData>
    ) {

        if (!eCommerceAvailable) changeState(NO_ECOMMERCE)
        else if (sellerCartDataList.firstOrNull {
            it.uiShoppingCart.items.isNotEmpty()
        } == null
        ) changeState(EMPTY)
        else changeState(FILLED)

        when (state) {
            NO_ECOMMERCE -> showNoEcommerce()
            EMPTY -> showEmptyState()
            FILLED -> showShoppingCartContent()
            UNDEFINED -> Unit
        }

        filledView.setData(isAlcoholPresent, sellerCartDataList)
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
        footerView.go()
    }

    override fun showNoEcommerce() {
        noEcommerceView.show()
        emptyView.hide()
        filledView.hide()
        footerView.go()
    }

    override fun changeState(newState: State) {
        if (newState != state) {
            state = newState
            onStateChange(state)
        }
    }

    override fun scrollToProduct(ean13: String) {
        filledView.scrollToProduct(ean13)
    }

    data class SellerCartViewData(
        val sellerId: String,
        val sellerName: String,
        val uiShoppingCart: UiCartV2,
        val universes: List<ProductCategory>,
        val uiBenefit: UiCartBenefits?,
        val animations: ShoppingCartAnimationsViewModel?
    )
}
