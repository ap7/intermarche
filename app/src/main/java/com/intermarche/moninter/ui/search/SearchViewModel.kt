package com.intermarche.moninter.ui.search

import com.intermarche.moninter.core.product.ProductQueryParameters
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.core.update
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.NetworkInfo
import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.combineWithShoppingCart
import com.jakewharton.rxrelay2.BehaviorRelay
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber
import java.util.Locale

class SearchViewModel(private val networkInfoStream: NetworkInfoStream,
                      private val productSearchRepository: ProductSearchRepository,
                      private val shoppingCart: ShoppingCart,
                      private val localPreferences: LocalPreferences,
                      private val locale: Locale,
                      private val resources: AndroidResources,
                      private val exceptionReporter: ExceptionReporter) {

    private val store = localPreferences.getDriveStore() ?: throw IllegalStateException("A drive store should be selected at this point !")
    private val queryParams = BehaviorSubject.createDefault<ProductQueryParameters>(ProductQueryParameters(store = store))
    private val errorsRelay = PublishRelay.create<Throwable>()
    private val retry = PublishRelay.create<Unit>()

    private val productsRelay = BehaviorRelay.create<SearchResult>()

    fun observeNetworkInfo(): Single<NetworkInfo> = networkInfoStream.observeNetworkInfo().firstOrError()

    fun observeSearchResults(scheduler: Scheduler = ItmSchedulers.io()): Observable<SearchResult> {
        if (!productsRelay.hasValue()) {
            queryParams
                    .filter{ it.searchText.isNotBlank() }
                    .map { query ->
                Query(storeId = query.store.id,
                      text = query.searchText,
                      pageIndex = query.page,
                      sortCriteria = query.sort.criteria,
                      sortOrder = query.sort.order)
            }
                    .switchMap { query ->
                        productSearchRepository.searchProduct(query).toObservable()
                                .subscribeOn(scheduler)
                                .doOnError { errorsRelay.accept(it) }
                                .retryWhen { retry }
                    }
                    .scan(ProductList.EMPTY_PRODUCT_LIST, { old, new ->
                        val oldPage = old.lastPageIndex
                        val newPage = new.lastPageIndex

                        when (newPage) {
                            1 -> new
                            oldPage + 1 -> new.copy(products = old.products + new.products)
                            else -> {
                                // Simply report error when unexpected page was found. This may be due to a server error.
                                exceptionReporter.reportError("Paging problem, requested $newPage when previous page was $oldPage. Query = ${queryParams.value}")
                                new
                            }
                        }
                    })
                    .filter { it.lastPageIndex > 0 }
                    .switchMap { productList ->
                        productList.products.combineWithShoppingCart(shoppingCart, locale, resources)
                                .map { SearchResult(it, productList.totalCount, productList.lastPageIndex) }
                    }
                    .subscribe(productsRelay)
        }
        return productsRelay
    }

    fun retrySearch(): Unit = retry.accept(Unit)

    fun setSearchQuery(query: String): Unit = queryParams.onNext(queryParams.value.copy(page = 1, searchText = query))

    fun setSort(sort: Sort): Unit = queryParams.onNext(queryParams.value.copy(sort = sort, page = 1))

    fun observeErrors(): Observable<Throwable> = errorsRelay

    fun getShoppingCartItem(ean13: String): ShoppingCart.Item? = shoppingCart[ean13]

    fun addOrUpdateShoppingCart(product: Product, newQuantity: Int): Unit = shoppingCart.update(product, newQuantity)

    fun observeShoppingCart() = observeShoppingCartForToolbar(localPreferences, shoppingCart)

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