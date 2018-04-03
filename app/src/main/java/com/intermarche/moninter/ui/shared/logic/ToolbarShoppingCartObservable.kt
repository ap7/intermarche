package com.intermarche.moninter.ui.shared.logic

import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.asObservable
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary.Model.EmptyCart
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary.Model.FilledCart
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary.Model.UnavailableCart
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.Observable
import java.util.Locale


fun observeShoppingCartForToolbar(userPreferences: LocalPreferences,
                                  shoppingCart: ShoppingCart): Observable<ToolbarShoppingCartSummary.Model> = Observable.create<Store> { emitter ->
    userPreferences.getDriveStore()?.let(emitter::onNext) ?: emitter.onError(StoreNotFoundException())
}
        .flatMap { store ->
            if (store.eCommerceIsAvailable()) {
                shoppingCart.asObservable()
                        .map { (price, count, _) ->
                            if (count == 0) EmptyCart
                            else FilledCart(PriceFormatter.format(Locale.getDefault(), currency, price), count)
                        }
            } else {
                Observable.just(UnavailableCart)
            }
        }
        .onErrorResumeNext { error: Throwable ->
            Observable.create<ToolbarShoppingCartSummary.Model> { emitter ->
                emitter.onNext(if (error is StoreNotFoundException) UnavailableCart else EmptyCart)
            }
        }
//        .publish()
        .replay(1)
        .refCount()
//        .autoConnect()

private class StoreNotFoundException : Exception()