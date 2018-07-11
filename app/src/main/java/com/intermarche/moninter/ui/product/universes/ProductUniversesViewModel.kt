package com.intermarche.moninter.ui.product.universes

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.category.GetUniversesUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.product.universes.view.UiCategory
import com.intermarche.moninter.ui.shared.logic.observeSearchAvailability
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import io.reactivex.Observable

class ProductUniversesViewModel(private val getUniverses: GetUniversesUseCase,
                                private val storesManager: UserStoresManager,
                                private val shoppingCart: ShoppingCart) {

    fun observeCategories(): Observable<List<MixedDelegate.Item>> = getUniverses.execute()
            .map { (shop, categories) ->
                mutableListOf<MixedDelegate.Item>().apply {
                    shop?.toUiShop()?.let { add(it) }
                    addAll(categories.map { UiCategory(it) })
                    toList()
                }
            }

    fun observeShoppingCart() = observeShoppingCartForToolbar(storesManager, shoppingCart)

    fun observeSearchAvailability() = observeSearchAvailability(storesManager)
}

