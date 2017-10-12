package com.intermarche.moninter.ui.home

import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import com.intermarche.moninter.data.ShoppingCart
import com.intermarche.moninter.data.IntermarcheLocalPreferences
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.Maybe
import io.reactivex.Observable
import java.util.Currency
import java.util.Locale

class HomeViewModel(private val shoppingCart: ShoppingCart,
                    private val locale: Locale,
                    private val userPreferences: IntermarcheLocalPreferences) {

    private val currency = Currency.getInstance("EUR")

    fun observeShoppingCart(): Observable<Pair<String, Int>> {
        return shoppingCart.observe().map { (price, count, _) -> Pair(PriceFormatter.format(locale, currency, price), count) }
    }

    fun observeStoreSaved(): Maybe<CharSequence> {
        return Maybe.create<CharSequence> { emitter ->
            userPreferences.getDriveStore()?.let { (id) ->
                emitter.onSuccess(SpannableStringBuilder(id)
                                          .apply { setSpan(StyleSpan(Typeface.BOLD_ITALIC), 0, id.length, Spannable.SPAN_INCLUSIVE_EXCLUSIVE) })
            } ?: emitter.onComplete()
        }
    }
}