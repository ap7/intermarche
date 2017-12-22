package com.intermarche.moninter.ui.home

import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.asObservable
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.Observable
import io.reactivex.Single
import java.util.Locale

class HomeViewModel(private val shoppingCart: ShoppingCart,
                    private val locale: Locale,
                    private val userPreferences: LocalPreferences) {

    fun observeShoppingCart(): Observable<Pair<String, Int>> {
        return shoppingCart.asObservable().map { (price, count, _) -> Pair(PriceFormatter.format(locale, currency, price), count) }
    }

    fun observeStoreSaved(): Single<Store> {
        return Single.create<Store> { emitter -> userPreferences.getDriveStore()?.let(emitter::onSuccess) ?: emitter.onError(NoStoreSelectedException()) }
    }

    class NoStoreSelectedException : Exception()
}