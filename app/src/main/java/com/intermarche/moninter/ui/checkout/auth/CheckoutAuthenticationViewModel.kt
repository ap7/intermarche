package com.intermarche.moninter.ui.checkout.auth

import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer.Event.SignIn
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.asObservable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Observable
import io.reactivex.rxkotlin.zipWith

class CheckoutAuthenticationViewModel(private val shoppingCart: ShoppingCart,
                                      private val storesManager: UserStoresManager,
                                      private val appLifeCycleSyncer: AppLifecycleSyncer) {

    private fun observeLifecycleEventResults() = appLifeCycleSyncer.observeLifecycleEventResult()

    private fun observeShoppingCartSyncChanges(): Observable<Boolean> = shoppingCart.asObservable()
            .map { (_, _, _, _, _, hasContentChanged) -> hasContentChanged }

    fun observeShopOrCartUpdates(): Observable<Pair<Boolean, Boolean>> {


        return observeLifecycleEventResults()
                .filter { event -> event is SignIn && event.isDone }
                .flatMap { observeShoppingCartSyncChanges() }
                .zipWith(storesManager.observeStoreStatus())
                { hasCartChanged: Boolean, storeStatus: StoreStatus -> Pair(hasCartChanged, storeStatus is StorePresent) }
    }

}

