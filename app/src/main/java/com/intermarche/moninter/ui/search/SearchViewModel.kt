package com.intermarche.moninter.ui.search

import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.product.ProductQueryParameters
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.core.update
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.NetworkInfo
import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.asObservable
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.combineWithShoppingCart
import com.intermarche.moninter.utils.PriceFormatter
import com.jakewharton.rxrelay2.BehaviorRelay
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.Single
import io.reactivex.rxkotlin.Observables
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber
import java.util.Locale

class SearchViewModel(private val networkInfoStream: NetworkInfoStream,
                      private val productSearchRepository: ProductSearchRepository,
                      private val shoppingCart: ShoppingCart,
                      localPreferences: LocalPreferences,
                      private val locale: Locale) {

    private val searchRelay = BehaviorRelay.create<String>()
    private val store = localPreferences.getDriveStore() ?: throw IllegalStateException("A drive store should be selected at this point !")
    private val queryParams = BehaviorSubject.createDefault<ProductQueryParameters>(ProductQueryParameters(store = store))
    private val errorsRelay = PublishRelay.create<Throwable>()
    private val retry = PublishRelay.create<Unit>()

    fun observeNetworkInfo(): Single<NetworkInfo> = networkInfoStream.observeNetworkInfo().firstOrError()

    fun observeSearchResults(scheduler: Scheduler = ItmSchedulers.io()): Observable<List<ProductCellLayout.Model>> {
        return Observables.combineLatest(searchRelay.filter { it.isNotBlank() },
                                         queryParams) { search, queryParams ->
            Query(storeId = queryParams.store.id,
                  text = search,
                  pageIndex = queryParams.page,
                  sortCriteria = queryParams.sort.criteria,
                  sortOrder = queryParams.sort.order)
        }
                .switchMap { query ->
                    productSearchRepository.searchProduct(query).toObservable()
                            .subscribeOn(scheduler)
                            .doOnError { errorsRelay.accept(it) }
                            .retryWhen { retry }/*{ errors ->
                                errors.zipWith(retry, BiFunction<Throwable, Unit, Throwable> { error, _ -> error })
                            }*/
                }
                .switchMap { productList ->
                    productList.products.combineWithShoppingCart(shoppingCart, locale)
                }
    }

    fun retrySearch(): Unit = retry.accept(Unit)

    fun setSearchQuery(query: CharSequence): Unit = searchRelay.accept(query.toString())

    fun setSort(sort: Sort): Unit = queryParams.onNext(queryParams.value.copy(sort = sort, page = 1))

    fun observeErrors(): Observable<Throwable> = errorsRelay

    fun getShoppingCartItem(ean13: String): ShoppingCart.Item? = shoppingCart[ean13]

    fun addOrUpdateShoppingCart(product: Product, newQuantity: Int): Unit = shoppingCart.update(product, newQuantity)

    fun observeShoppingCart(): Observable<Triple<String, Int, Collection<ShoppingCart.Item>>> {
        return shoppingCart.asObservable().
                doOnNext { Timber.i("New ShoppingCart -> ${it.third}") }
                .map { (price, count, items) -> Triple(PriceFormatter.format(locale, currency, price), count, items) }
    }

    fun nextPage() {
        val currentParams = queryParams.value
        queryParams.onNext(currentParams.copy(page = currentParams.page + 1))
    }

}
