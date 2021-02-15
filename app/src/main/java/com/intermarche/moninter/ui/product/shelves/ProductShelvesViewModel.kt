package com.intermarche.moninter.ui.product.shelves

import androidx.databinding.ObservableBoolean
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.product.UiCategory
import com.intermarche.moninter.ui.shared.logic.observeSearchTextAvailability
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import io.reactivex.Observable

class ProductShelvesViewModelFactory(private val repository: ProductCategoryRepository,
                                     private val shoppingCart: ShoppingCart,
                                     private val storesManager: UserStoresManager) {
    fun supply() = ProductShelvesViewModel(repository, shoppingCart, storesManager)
}

class ProductShelvesViewModel(private val repository: ProductCategoryRepository,
                              private val shoppingCart: ShoppingCart,
                              private val storesManager: UserStoresManager) : ViewModel() {

    val isShelveAlcoholVisible = ObservableBoolean(false)

    fun observeCategories(parent: ProductCategory): Observable<List<UiCategory>> {
        parent.isPresentAlcoholProduct?.let {
            if (FeatureFlippingConfig.isMlAlcoolEnabled() && it) {
                isShelveAlcoholVisible.set(true)
            }
        }

        return repository.observeCategories(parent)
                .map { categories -> categories.map { UiCategory(it) } }
    }

    fun observeShoppingCart() = observeShoppingCartForToolbar(storesManager, shoppingCart)

    fun observeSearchAvailability() = observeSearchTextAvailability(storesManager)
}
