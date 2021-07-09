package com.intermarche.moninter.ui.cart.view

import com.intermarche.moninter.ui.cart.view.BaseShoppingCartView.State.UNDEFINED

abstract class BaseShoppingCartView {

    internal var state = UNDEFINED

    abstract fun showShoppingCartContent()
    abstract fun showEmptyState()
    abstract fun showNoEcommerce()
    abstract fun changeState(newState: State)
    abstract fun startLoading()
    abstract fun stopLoading()
    abstract fun scrollToProduct(ean13: String)
    abstract fun onRecommendationSet()
    abstract fun onRecommendationUnSet()


    enum class State { UNDEFINED, NO_ECOMMERCE, EMPTY, FILLED }

}