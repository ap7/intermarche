package com.intermarche.moninter.ui.store.shop

import com.intermarche.moninter.core.update
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.shop.GetShopUseCase
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.mapStateWithRetry
import com.intermarche.moninter.ui.shared.logic.observeSearchAvailability
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Scheduler
import java.util.Locale

class ShopViewModel(private val getShopUseCase: GetShopUseCase,
                    private val shoppingCart: ShoppingCart,
                    private val storesManager: UserStoresManager) {

    private val retry = PublishRelay.create<Unit>()

    fun observeShop(shopId: String,
                    imageUrl: String,
                    scheduler: Scheduler = ItmSchedulers.io()): Observable<State<Shop>> {
        return getShopUseCase.execute(shopId, imageUrl)
                .toObservable()
                .subscribeOn(scheduler)
                .mapStateWithRetry(retry)
    }

    fun retry() {
        retry.accept(Unit)
    }

    fun observeShoppingCart() = observeShoppingCartForToolbar(storesManager, shoppingCart)

    fun observeSearchAvailability() = observeSearchAvailability(storesManager)

    fun getShoppingCartItem(ean13: String): ShoppingCart.Item? = shoppingCart[ean13]

    fun addOrUpdateShoppingCart(product: Product, quantity: Int): Unit = shoppingCart.update(product, quantity)
}
