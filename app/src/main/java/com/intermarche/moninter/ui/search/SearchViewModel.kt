package com.intermarche.moninter.ui.search

import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.getQuantityLabel
import com.intermarche.moninter.data.network.NetworkInfo
import com.intermarche.moninter.data.network.NetworkInfoService
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.asObservable
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ProductRepository
import com.intermarche.moninter.domain.product.ProductRepository.Query
import com.intermarche.moninter.domain.product.ProductRepository.SortOrder
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.utils.PriceFormatter
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.Single
import io.reactivex.functions.BiFunction
import io.reactivex.functions.Function4
import io.reactivex.rxkotlin.Observables
import timber.log.Timber
import java.text.DecimalFormatSymbols
import java.util.Locale

class SearchViewModel(private val networkInfoService: NetworkInfoService,
                      private val productRepository: ProductRepository,
                      private val shoppingCart: ShoppingCart,
                      private val localPreferences: LocalPreferences,
                      private val locale: Locale) {

    private val queryRelay = PublishRelay.create<String>()
    private val paginationRelay = PublishRelay.create<Int>()
    private val sortOrderRelay = PublishRelay.create<SortOrder>()
    private val errorsRelay = PublishRelay.create<Throwable>()
    private val retryRelay = PublishRelay.create<Int>()

    fun observeNetworkInfo(): Single<NetworkInfo> {
        return Single.create<NetworkInfo> { emitter -> emitter.onSuccess(networkInfoService.getNetworkInfo()) }
    }

    fun observeSearchResults(scheduler: Scheduler = ItmSchedulers.io()): Observable<List<ProductCellLayout.Model>> {
        return Observable
                .combineLatest(queryRelay.filter { it.isNotBlank() },
                               paginationRelay.startWith(0),
                               sortOrderRelay.startWith(SortOrder.DEFAULT),
                               Single.create<String> { emitter ->
                                   localPreferences.getDriveStore()?.let { emitter.onSuccess(it.id) } ?: emitter.onError(NullPointerException("Store not registered"))
                               }.toObservable(),
                               Function4<String, Int, SortOrder, String, Query> { query, page, sortOrder, posId ->
                                   Query(posId, query, page, sortOrder)
                               }
                )
                .switchMap { query ->
                    productRepository.searchProduct(query).toObservable()
                            .subscribeOn(scheduler)
                            .doOnError { errorsRelay.accept(it) }
                            .retryWhen { errors ->
                                errors.zipWith(retryRelay, BiFunction<Throwable, Int, Throwable> { error, _ -> error })
                            }

                }
                .doOnNext { Timber.i("New search products -> $it") }
                .flatMap { products ->
                    val shoppingCartObservable = shoppingCart.asObservable().map { it.third.associateBy { it.product.ean13 } }
                            .doOnNext { Timber.i("New ShoppingCart -> ${it.values}") }
                    Observables
                            .combineLatest(shoppingCartObservable, Observable.just(products))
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

    fun retrySearch() {
        retryRelay.accept(1)
    }

    fun setSearchQuery(query: CharSequence) {
        queryRelay.accept(query.toString())
    }

    fun setSortOrder(sortOrder: SortOrder) {
        sortOrderRelay.accept(sortOrder)
    }

    fun addToShoppingCart(product: Product): ShoppingCart.Item {
        return shoppingCart.add(product)
    }

    fun getShoppingCartItem(ean13: String): ShoppingCart.Item? {
        return shoppingCart.get(ean13)
    }

    fun updateShoppingCart(ean13: String, newQuantity: Int): ShoppingCart.Item? {
        return shoppingCart.update(ean13, newQuantity)
    }

    fun observeShoppingCart(): Observable<Triple<String, Int, Collection<ShoppingCart.Item>>> {
        return shoppingCart.asObservable().doOnNext { Timber.i("TOTOTOTOT New ShoppingCart 2 -> ${it.third}") }.map { (price, count, items) -> Triple(PriceFormatter.format(locale, currency, price), count, items) }
    }

    fun observeErrors(): Observable<Throwable> {
        return errorsRelay
    }
}
