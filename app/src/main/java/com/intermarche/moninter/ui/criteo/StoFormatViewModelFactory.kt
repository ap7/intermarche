package com.intermarche.moninter.ui.criteo

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.ProductRegularListener

class StoFormatViewModelFactory(
        private val shoppingCart: ShoppingCart,
        private val storesManager: UserStoresManager,
        private val productSearchRepository: ProductSearchRepository) {
    fun supply(): ButterflyViewModel {
        return ButterflyViewModel(shoppingCart, storesManager, productSearchRepository)
    }

    fun supplyFlagship(flagShipProductListener: ProductRegularListener, resources: AndroidResources, bannerClickListener: FlagShipBannerClickListener?): FlagshipViewModel {
        return FlagshipViewModel(shoppingCart, storesManager, productSearchRepository, resources, flagShipProductListener, bannerClickListener)
    }
}