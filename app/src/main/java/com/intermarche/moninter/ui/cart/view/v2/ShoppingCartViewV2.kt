package com.intermarche.moninter.ui.cart.view.v2

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.cart.ShoppingCartAnimationsViewModel
import com.intermarche.moninter.ui.cart.UiCartBenefits
import com.intermarche.moninter.ui.cart.UiCartV2
import com.intermarche.moninter.ui.cart.view.BaseShoppingCartView
import com.intermarche.moninter.ui.cart.view.BaseShoppingCartView.State.EMPTY
import com.intermarche.moninter.ui.cart.view.BaseShoppingCartView.State.FILLED
import com.intermarche.moninter.ui.cart.view.BaseShoppingCartView.State.NO_ECOMMERCE
import com.intermarche.moninter.ui.cart.view.BaseShoppingCartView.State.UNDEFINED
import com.intermarche.moninter.ui.cart.view.EmptyCartView
import com.intermarche.moninter.ui.cart.view.NoEcommerceCartView
import com.intermarche.moninter.ui.widget.CartFooterView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show

class ShoppingCartViewV2(private val filledView: FilledCartViewV2,
                         private val emptyView: EmptyCartView,
                         private val noEcommerceView: NoEcommerceCartView,
                         private val footerView: CartFooterView,
                         private val onStateChange: (State) -> Unit) : BaseShoppingCartView() {

    fun setData(eCommerceAvailable: Boolean, isAlcoholPresent: Boolean, shopppingCartViewData: List<SellerCartViewData>) {
        updateViews(eCommerceAvailable, isAlcoholPresent, shopppingCartViewData)
    }

    private fun updateViews(eCommerceAvailable: Boolean,
                            isAlcoholPresent: Boolean,
                            sellerCartDataList: List<SellerCartViewData>) {


        if (!eCommerceAvailable) changeState(NO_ECOMMERCE)
        else if (sellerCartDataList.firstOrNull {
                    it.uiShoppingCart.items.isNotEmpty()
                } == null) changeState(EMPTY)
        else changeState(FILLED)

        when (state) {
            NO_ECOMMERCE -> showNoEcommerce()
            EMPTY -> showEmptyState()
            FILLED -> showShoppingCartContent()
            UNDEFINED -> Unit
        }

        filledView.setData(isAlcoholPresent, sellerCartDataList)

        val itemCount = sellerCartDataList.flatMap { it.uiShoppingCart.items }.count()
        val totalEco = sellerCartDataList.map { it.uiBenefit?.totalDiscountSource ?: 0.0 }.sum()
        val totalPrice = sellerCartDataList.map { it.uiShoppingCart.totalPrice }.sum()

        footerView.setTotalProducts(itemCount)

        footerView.setTotalPrice(totalPrice)

        footerView.setEconomies(totalEco)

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

    override fun startLoading() {
        footerView.setLoading(true)
    }

    override fun stopLoading() {
        footerView.setLoading(false)
    }

    override fun scrollToProduct(ean13: String) {
        filledView.scrollToProduct(ean13)
    }

    override fun onRecommendationSet() {
        footerView.setNextText(R.string.cart_recommendation_cta)
    }

    override fun onRecommendationUnSet() {
        footerView.setNextText(R.string.next)

    }

    data class SellerCartViewData(val sellerId: String,
                                  val sellerName: String,
                                  val uiShoppingCart: UiCartV2,
                                  val universes: List<ProductCategory>,
                                  val uiBenefit: UiCartBenefits?,
                                  val animations: ShoppingCartAnimationsViewModel?)
}