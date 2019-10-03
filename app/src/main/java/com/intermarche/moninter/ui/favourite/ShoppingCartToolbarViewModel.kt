package com.intermarche.moninter.ui.favourite

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar

class ShoppingCartToolbarViewModel(private val shoppingCart: ShoppingCart,
                                   private val storesManager: UserStoresManager) {
    fun observeShoppingCart() = observeShoppingCartForToolbar(storesManager, shoppingCart)

    fun observeSearchAvailability() = com.intermarche.moninter.ui.shared.logic.observeSearchAvailability(storesManager)
}