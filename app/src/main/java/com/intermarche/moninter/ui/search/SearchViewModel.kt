package com.intermarche.moninter.ui.search

import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.product.ProductQueryParameters
import com.intermarche.moninter.core.update
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.NetworkInfo
import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.asObservable
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ProductRepository
import com.intermarche.moninter.domain.product.SortOrder
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.map
import com.intermarche.moninter.utils.PriceFormatter
import com.jakewharton.rxrelay2.BehaviorRelay
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.Single
import io.reactivex.functions.BiFunction
import io.reactivex.rxkotlin.Observables
import timber.log.Timber
import java.util.Locale

class SearchViewModel(private val networkInfoStream: NetworkInfoStream,
                      private val productRepository: ProductRepository,
                      private val shoppingCart: ShoppingCart,
                      localPreferences: LocalPreferences,
                      private val locale: Locale) {

    private val searchRelay = BehaviorRelay.create<String>()
    private val queryParams = ProductQueryParameters(localPreferences)
    private val errorsRelay = PublishRelay.create<Throwable>()

    fun observeNetworkInfo(): Single<NetworkInfo> = networkInfoStream.observeNetworkInfo().firstOrError()

    fun observeSearchResults(scheduler: Scheduler = ItmSchedulers.io()): Observable<List<ProductCellLayout.Model>> {
        return Observables.combineLatest(searchRelay.filter { it.isNotBlank() },
                                         queryParams.observePagination(),
                                         queryParams.observeSortOrder(),
                                         queryParams.observeStore()) { search, page, sortOrder, storeId -> ProductRepository.Query(storeId, search, page, sortOrder) }
                .switchMap { query ->
                    productRepository.searchProduct(query).toObservable()
                            .subscribeOn(scheduler)
                            .doOnError { errorsRelay.accept(it) }
                            .retryWhen { errors ->
                                errors.zipWith(queryParams.observeRetry(), BiFunction<Throwable, Int, Throwable> { error, _ -> error })
                            }
                }.map(shoppingCart, locale)
    }

    fun retrySearch(): Unit = queryParams.retry()

    fun setSearchQuery(query: CharSequence): Unit = searchRelay.accept(query.toString())

    fun setSortOrder(sortOrder: SortOrder): Unit = queryParams.setSortOrder(sortOrder)

    fun observeErrors(): Observable<Throwable> = errorsRelay

    fun getShoppingCartItem(ean13: String): ShoppingCart.Item? = shoppingCart[ean13]

    fun addOrUpdateShoppingCart(product: Product, newQuantity: Int): Unit = shoppingCart.update(product, newQuantity)

    fun observeShoppingCart(): Observable<Triple<String, Int, Collection<ShoppingCart.Item>>> {
        return shoppingCart.asObservable().
                doOnNext { Timber.i("New ShoppingCart -> ${it.third}") }
                .map { (price, count, items) -> Triple(PriceFormatter.format(locale, currency, price), count, items) }
    }
}
