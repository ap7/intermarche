package com.intermarche.moninter.ui.product.families

import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.product.UiCategory
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.logic.observeSearchAvailability
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import io.reactivex.Observable

class ProductFamiliesViewModel(private val repository: ProductCategoryRepository,
                               override val shoppingCart: ShoppingCart,
                               private val storesManager: UserStoresManager,
                               userSession: UserSession,
                               tagContext: TagContext) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext) {

    fun observeFamilies(parent: ProductCategory): Observable<List<UiCategory>> = repository.observeCategories(parent)
            .map { categories -> categories.map { UiCategory(it) } }

    fun observeShoppingCart() = observeShoppingCartForToolbar(storesManager, shoppingCart)

    fun observeSearchAvailability() = observeSearchAvailability(storesManager)

    fun getShoppingCartItem(ean13: String, offerId: String?): ShoppingCart.Item? = if (offerId == null) shoppingCart[ean13] else shoppingCart[ean13, offerId]

}
