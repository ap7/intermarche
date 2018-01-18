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
import com.intermarche.moninter.domain.product.search.ProductList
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

    private val productsRelay = BehaviorRelay.create<SearchResult>()

    fun observeNetworkInfo(): Single<NetworkInfo> = networkInfoStream.observeNetworkInfo().firstOrError()

    fun observeSearchResults(scheduler: Scheduler = ItmSchedulers.io()): Observable<SearchResult> {
        if (!productsRelay.hasValue()) {
            Observables.combineLatest(searchRelay.filter { it.isNotBlank() },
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
                                .retryWhen { retry }
                    }
                    .scan(ProductList.EMPTY_PRODUCT_LIST, {old, new ->
                        val oldPage = old.lastPageIndex
                        val newPage = new.lastPageIndex

                        when (newPage) {
                            1 -> new
                            oldPage + 1 -> new.copy(products = old.products + new.products)
                            else -> throw IllegalStateException("Should not have page $newPage when old page was $oldPage")
                        }
                    })
                    .filter { it.lastPageIndex > 0 }
                    .switchMap { productList ->
                        productList.products.combineWithShoppingCart(shoppingCart, locale)
                                .map { SearchResult(it, productList.totalCount, productList.lastPageIndex) }
                    }
                    .subscribe(productsRelay)
        }
        return productsRelay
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
        val lastPage = if (productsRelay.hasValue()) productsRelay.value.lastPageIndex
        else {
            Timber.w("Model should have hold a last page index before calling nextPage")
            0
        }
        queryParams.onNext(currentParams.copy(page = lastPage + 1))
    }

}


data class SearchResult(val models: List<ProductCellLayout.Model>, val totalProductCount: Int, val lastPageIndex: Int)