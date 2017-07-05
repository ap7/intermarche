package com.intermarche.moninter.ui.home

import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import com.intermarche.moninter.data.ShoppingCart
import com.intermarche.moninter.data.UserPreferences
import com.intermarche.moninter.utils.PriceFormatter
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import java.util.Currency
import java.util.Locale

class HomeViewModel(private val shoppingCart: ShoppingCart,
                    private val locale: Locale,
                    private val userPreferences: UserPreferences) {

    private val currency = Currency.getInstance("EUR")
    private val selectorRelay = PublishRelay.create<Boolean>()

    fun observeShoppingCart(): Observable<Pair<String, Int>> {
        return shoppingCart.observe().map { (price, count, _) -> Pair(PriceFormatter.format(locale, currency, price), count) }
    }

    fun observeStoreSaved(): Observable<CharSequence> {
        return selectorRelay
                .map {
                    userPreferences.storeId
                            .let { storeId ->
                                SpannableStringBuilder(storeId)
                                        .apply { setSpan(StyleSpan(Typeface.BOLD_ITALIC), 0, storeId.length, Spannable.SPAN_INCLUSIVE_EXCLUSIVE) }
                            }
                }
    }

    fun selectorClick(selected: Boolean) {
        selectorRelay.accept(selected)
    }

    fun saveStore(value: String){
        userPreferences.storeId = value
    }

    fun removeStore(){
        userPreferences.removeStore()
    }

    fun containsStore(): Boolean{
       return userPreferences.containsStore()
    }
}