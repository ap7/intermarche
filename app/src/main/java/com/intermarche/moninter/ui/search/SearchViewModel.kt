package com.intermarche.moninter.ui.search

import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import com.intermarche.moninter.data.Product
import com.intermarche.moninter.data.ProductRepository
import com.intermarche.moninter.data.ProductRepository.Query
import com.intermarche.moninter.data.ShoppingCart
import com.intermarche.moninter.network.NetworkInfo
import com.intermarche.moninter.network.NetworkInfoService
import com.intermarche.moninter.utils.PriceFormatter
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.Single
import io.reactivex.functions.BiFunction
import io.reactivex.schedulers.Schedulers
import java.util.Currency
import java.util.Locale

class SearchViewModel(private val networkInfoService: NetworkInfoService,
                      private val productRepository: ProductRepository,
                      private val shoppingCart: ShoppingCart,
                      private val locale: Locale) {

    private val currency = Currency.getInstance("EUR")
    private val queryRelay = PublishRelay.create<Query>()
    private val errorsRelay = PublishRelay.create<Throwable>()
    private val retryRelay = PublishRelay.create<Int>()

    fun observeNetworkInfo(): Single<NetworkInfo> {
        return Single.create<NetworkInfo> { emitter -> emitter.onSuccess(networkInfoService.getNetworkInfo()) }
    }

    fun observeSearchResults(scheduler: Scheduler = Schedulers.io()): Observable<List<ProductCellLayout.Model>> {
        return queryRelay
                .switchMap { query ->
                    productRepository.searchProduct(query).toObservable()
                            .subscribeOn(scheduler)
                            .doOnError { errorsRelay.accept(it) }
                            .retryWhen { errors ->
                                errors.zipWith(retryRelay, BiFunction<Throwable, Int, Throwable> { error, _ -> error })
                            }

                }
                .flatMap { products ->
                    Observable.fromIterable(products)
                            .map { product ->
                                val item = shoppingCart.get(product.ean13)
                                val quantity = item?.quantity ?: 0
                                val description = SpannableStringBuilder(if (product.brand != null) "${product.brand} ${product.label}" else product.label).apply {
                                    setSpan(StyleSpan(Typeface.BOLD), 0, product.brand?.length ?: product.label.length, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                                }
                                ProductCellLayout.Model(product,
                                                        description,
                                                        product.conditioning,
                                                        PriceFormatter.format(locale, currency, product.price),
                                                        "${PriceFormatter.format(locale, currency, product.measureUnit.price)}/${product.measureUnit.label}",
                                                        product.imageUrl,
                                                        quantity)
                            }
                            .toList().toObservable()
                }
    }

    fun retrySearch() {
        retryRelay.accept(1)
    }

    fun setSearchQuery(pos: Int, query: CharSequence) {
        queryRelay.accept(Query(pos, query.toString()))
    }

    fun addToShoppingCart(product: Product): ShoppingCart.Item {
        return shoppingCart.add(product)
    }

    fun removeFromShoppingCart(ean13: String): ShoppingCart.Item? {
        return shoppingCart.remove(ean13)
    }

    fun observeShoppingCart(): Observable<Pair<String, Int>> {
        return shoppingCart.observe().map { (price, count, _) -> Pair(PriceFormatter.format(locale, currency, price), count) }
    }

    fun observeErrors(): Observable<Throwable> {
        return errorsRelay
    }

}
