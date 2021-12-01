package com.intermarche.moninter.ui.criteo

import androidx.lifecycle.ViewModel
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager


class ButterFlyViewModelContainer(shoppingCart: ShoppingCart,
                                  storesManager: UserStoresManager,
                                  productSearchRepository: ProductSearchRepository,
                                  tagManager: TagManager) : ViewModel() {
    val butterflyViewModel: ButterflyViewModel = ButterflyViewModel(shoppingCart, storesManager, productSearchRepository, tagManager)
}

class StoFormatViewModelFactory(
        private val shoppingCart: ShoppingCart,
        private val storesManager: UserStoresManager,
        private val productSearchRepository: ProductSearchRepository) {
    fun supply(tagManager: TagManager): ButterFlyViewModelContainer {
        return ButterFlyViewModelContainer(shoppingCart, storesManager, productSearchRepository, tagManager)

    }

}
