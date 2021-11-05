package com.intermarche.moninter.ui.criteo

import androidx.lifecycle.ViewModel
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.ProductRegularListener


class ButterFlyViewModelContainer :ViewModel(){
    lateinit var butterflyViewModel: ButterflyViewModel
}

class StoFormatViewModelFactory(
        private val shoppingCart: ShoppingCart,
        private val storesManager: UserStoresManager,
        private val productSearchRepository: ProductSearchRepository) {
    fun supply(tagManager: TagManager): ButterFlyViewModelContainer {
       return ButterFlyViewModelContainer().apply {
            butterflyViewModel = ButterflyViewModel(shoppingCart, storesManager, productSearchRepository,tagManager)
        }

    }

}
