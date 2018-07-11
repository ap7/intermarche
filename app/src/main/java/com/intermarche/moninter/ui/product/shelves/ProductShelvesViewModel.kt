package com.intermarche.moninter.ui.product.shelves

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.product.UiCategory
import com.intermarche.moninter.ui.shared.logic.observeSearchAvailability
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import io.reactivex.Observable
import java.util.Locale

class ProductShelvesViewModel(private val repository: ProductCategoryRepository,
                              private val shoppingCart: ShoppingCart,
                              private val storesManager: UserStoresManager) {

    fun observeCategories(parent: ProductCategory): Observable<List<UiCategory>> = repository.observeCategories(parent)
            .map { categories -> categories.map { UiCategory(it) } }

    fun observeShoppingCart() = observeShoppingCartForToolbar(storesManager, shoppingCart)

    fun observeSearchAvailability() = observeSearchAvailability(storesManager)
}
