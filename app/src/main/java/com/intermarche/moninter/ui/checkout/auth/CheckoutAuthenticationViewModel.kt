package com.intermarche.moninter.ui.checkout.auth

import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Observable
import io.reactivex.rxkotlin.Observables

class CheckoutAuthenticationViewModel(private val shoppingCart: ShoppingCart,
                                      private val storesManager: UserStoresManager,
                                      private val userSession: UserSession) {

    private fun observeShoppingCartSyncChanges(): Observable<Boolean> = shoppingCart.observeItems()
            .distinctUntilChanged()
            .skip(1)// Ignore first event, which represents the initial state
            .map { true }
            .startWith(false)

    fun observeShopOrCartUpdates(): Observable<Pair<Boolean, Boolean>> = Observables.combineLatest(
            observeShoppingCartSyncChanges(),
            storesManager.observeStoreStatus()
    ) { hasCartChanged: Boolean, storeStatus: StoreStatus -> Pair(hasCartChanged, storeStatus is StorePresent) }
    fun isUserSignedIn ()=userSession.isSignedIn()
}

