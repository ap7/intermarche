package com.intermarche.moninter.ui.home

import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import com.intermarche.moninter.data.AndroidSharedPreferencesStorage
import com.intermarche.moninter.data.ShoppingCart
import com.intermarche.moninter.rx.ItmSchedulers
import com.intermarche.moninter.utils.PriceFormatter
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Scheduler
import java.util.Currency
import java.util.Locale

class HomeViewModel(private val shoppingCart: ShoppingCart,
                    private val locale: Locale,
                    private val sharedPreferencesStorage: AndroidSharedPreferencesStorage) {

    private val currency = Currency.getInstance("EUR")
    private val selectorRelay = PublishRelay.create<Boolean>()

    fun observeShoppingCart(): Observable<Pair<String, Int>> {
        return shoppingCart.observe().map { (price, count, _) -> Pair(PriceFormatter.format(locale, currency, price), count) }
    }

    fun observeStoreSaved(): Observable<CharSequence> {
        return selectorRelay
                .switchMap {
                    sharedPreferencesStorage.observeStoreSaved()
                            .doOnSuccess { string ->
                                SpannableStringBuilder(string)
                                        .apply { setSpan(StyleSpan(Typeface.BOLD_ITALIC), 0, string.length, Spannable.SPAN_INCLUSIVE_EXCLUSIVE) }
                            }
                            .toObservable()
                }
    }

    fun selectorClick(selected: Boolean) {
        selectorRelay.accept(selected)
    }
}