package com.intermarche.moninter.ui.checkout.auth

import com.intermarche.moninter.core.StoreUpdatesTracker
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer.Event.SignIn
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.asObservable
import io.reactivex.Observable
import io.reactivex.functions.BiFunction

class CheckoutAuthenticationViewModel(private val shoppingCart: ShoppingCart,
                                      private val appLifeCycleSyncer: AppLifecycleSyncer,
                                      private val storeUpdatesTracker: StoreUpdatesTracker) {

    private fun observeLifecycleEventResults() = appLifeCycleSyncer.observeLifecycleEventResult()

    private fun observeShoppingCartSyncChanges(): Observable<Boolean> = shoppingCart.asObservable()
            .map { (_, _, _, _, _, hasContentChanged) -> hasContentChanged }

    fun observeStoreOrCartUpdates(): Observable<Pair<Boolean, Boolean>> {
        return observeLifecycleEventResults()
                .filter { event -> event is SignIn && event.isDone }
                .flatMap { observeShoppingCartSyncChanges() }
                .zipWith(storeUpdatesTracker.observeUpdatesSubject(),
                         BiFunction<Boolean, Boolean, Pair<Boolean, Boolean>> { hasContentChanged, hasStoreBeenUpdated -> hasContentChanged to hasStoreBeenUpdated })
    }

}