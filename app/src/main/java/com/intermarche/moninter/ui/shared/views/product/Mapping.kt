package com.intermarche.moninter.ui.shared.views.product

import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.getQuantityLabel
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.asObservable
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.Observable
import io.reactivex.rxkotlin.Observables
import timber.log.Timber
import java.text.DecimalFormatSymbols
import java.util.Locale


fun Observable<List<Product>>.map(shoppingCart: ShoppingCart, locale: Locale): Observable<List<ProductCellLayout.Model>> {
    return doOnNext { Timber.i("New search products -> $it") }
            .switchMap { products ->
                val shoppingCartObservable = shoppingCart.asObservable().map { it.third.associateBy { it.product.ean13 } }
                        .doOnNext { Timber.i("New ShoppingCart ") }
                Observables.combineLatest(shoppingCartObservable, Observable.just(products))
                        .flatMap { (shoppingCart, products) ->
                            Observable.fromIterable(products).map { product ->

                                val item = shoppingCart[product.ean13]
                                val quantity = item?.quantity ?: 0
                                val quantityLabel = item?.getQuantityLabel(locale) ?: ""
                                val description = SpannableStringBuilder(if (product.brand != null) "${product.brand} - ${product.label}" else product.label).apply {
                                    setSpan(StyleSpan(Typeface.BOLD), 0, product.brand?.let { it.length + 2 } ?: 0, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                                }
                                val priceString = PriceFormatter.format(locale, currency, product.price)
                                val originPrice = product.priceOrigin?.let {
                                    PriceFormatter.format(locale, currency, it) as CharSequence
                                }
                                val floatIndex = priceString.indexOf(DecimalFormatSymbols(locale).decimalSeparator)
                                val price = SpannableStringBuilder(priceString).apply {
                                    setSpan(RelativeSizeSpan(1.55f), 0, if (floatIndex != -1) floatIndex else 0, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                                }
                                val unitMeasurePrice = "${PriceFormatter.format(locale, product.measureUnitCalculated.price)} ${product.measureUnitCalculated.label}"
                                ProductCellLayout.Model(product, quantity, quantityLabel, description, price, originPrice, unitMeasurePrice)
                            }.toList().toObservable()
                        }
            }
}