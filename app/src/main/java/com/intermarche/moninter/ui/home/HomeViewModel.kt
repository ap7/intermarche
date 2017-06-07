package com.intermarche.moninter.ui.home

import com.intermarche.moninter.data.ShoppingCart
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.Observable
import java.util.Currency
import java.util.Locale

class HomeViewModel(private val shoppingCart: ShoppingCart,
                    private val locale: Locale) {

    private val currency = Currency.getInstance("EUR")

    fun observeShoppingCart(): Observable<Pair<String, Int>> {
        return shoppingCart.observe().map { (price, count, _) -> Pair(PriceFormatter.format(locale, currency, price), count) }
    }

}