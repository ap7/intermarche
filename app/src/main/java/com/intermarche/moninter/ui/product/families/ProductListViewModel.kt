package com.intermarche.moninter.ui.product.families

import com.intermarche.moninter.core.product.ProductQueryParameters
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.core.update
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.combineWithShoppingCart
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.shared.views.product.filter.toUiModel
import com.jakewharton.rxrelay2.BehaviorRelay
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.functions.BiFunction
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber
import java.util.Locale

class ProductListViewModel(private val productSearchRepository: ProductSearchRepository,
                           private val shoppingCart: ShoppingCart,
                           localPreferences: LocalPreferences,
                           private val locale: Locale,
                           private val resources: AndroidResources,
                           private val exceptionReporter: ExceptionReporter) {

    private val store = localPreferences.getDriveStore() ?: throw IllegalStateException("A drive store should be selected at this point !")
    private val queryParams = BehaviorRelay.createDefault<ProductQueryParameters>(ProductQueryParameters(store = store))
    private val errorsRelay = PublishRelay.create<Throwable>()
    private val retry = PublishRelay.create<Unit>()

    /**
     * Used to keep a state when pager returns to current fragment, to avoid reloading all data.
     */
    private val lastSuccessfulResultRelay = BehaviorRelay.create<ProductListResult>()

    /**
     * Subject to observe current state (loading, error, success).
     */
    private val currentStateSubject = BehaviorSubject.create<State<ProductListResult>>()

    /**
     * Observe the product list for the given category. Resilient to subscribe/unsubscribe, will
     * return the latest result when re-subscribing to it.
     */
    fun observeProductList(category: ProductCategory, scheduler: Scheduler = ItmSchedulers.io()): Observable<ProductListResult> {
        if (!lastSuccessfulResultRelay.hasValue()) {
            queryParams.map { (store, page, filters, sort) ->
                Pair(filters,
                     Query(storeId = store.id,
                           categoryId = category.id,
                           pageIndex = page,
                           sortCriteria = sort.criteria,
                           sortOrder = sort.order,
                           filters = filters))
            }
                    .doOnNext { currentStateSubject.onNext(State.Loading()) }
                    .switchMap { (filters, query) ->
                        Timber.v("Requested $query")
                        productSearchRepository.searchProduct(query).toObservable()
                                .subscribeOn(scheduler)
                                .doOnError {
                                    errorsRelay.accept(it)
                                    currentStateSubject.onNext(State.Error(it))
                                }
                                .retryWhen { errors ->
                                    errors.zipWith(retry, BiFunction<Throwable, Unit, Throwable> { error, _ -> error })
                                }
                                .map { Pair(filters, it) }
                    }
                    .scan(emptyList<Query.Filter>() to ProductList.EMPTY_PRODUCT_LIST, { old, new ->
                        val (_, oldLastPage, _, oldProducts, _) = old.second
                        val (_, newLastPage, _, newProducts, _) = new.second

                        when {
                            newLastPage == 1 -> new
                            oldLastPage == newLastPage - 1 -> new.first to new.second.copy(products = oldProducts + newProducts)
                            else -> {
                                // Paging unexpected error : the ongoing page is not what it should be. Anyway, show result to user
                                exceptionReporter.reportError("Paging problem, requested $newLastPage when previous page was $oldLastPage. Query = ${queryParams.value}")
                                new
                            }
                        }
                    })
                    .doOnError {
                        Timber.w(it, "Error while loading products")
                        errorsRelay.accept(it)
                        currentStateSubject.onNext(State.Error(it))
                    }
                    .filter { (_, products) -> products.lastPageIndex > 0 }
                    .switchMap { (currentFilters, productList) ->
                        productList.products.combineWithShoppingCart(shoppingCart, locale, resources)
                                .map { products ->
                                    ProductListResult(products = products,
                                                      filters = productList.filters.toUiModel(Mode.CATEGORY).mapWithSelections(currentFilters),
                                                      totalProductCount = productList.totalCount,
                                                      lastPageIndex = productList.lastPageIndex
                                    )
                                }
                    }
                    .doOnNext { currentStateSubject.onNext(State.Success(it)) }
                    .subscribe(lastSuccessfulResultRelay)
        }
        return lastSuccessfulResultRelay
    }


    fun retrySearch(): Unit = retry.accept(Unit)

    fun setSort(sort: Sort): Unit = queryParams.accept(queryParams.value.copy(sort = sort, page = 1))

    fun setFilters(filters: List<UiFilterGroup>) {
        queryParams.accept(queryParams.value.copy(filters = filters.toSelectedFilters(), page = 1))
    }

    fun observeErrors(): Observable<Throwable> = errorsRelay

    fun addOrUpdateShoppingCart(product: Product, newQuantity: Int): Unit = shoppingCart.update(product, newQuantity)

    fun nextPage(): Unit {
        val currentParams = queryParams.value
        val lastPage = if (lastSuccessfulResultRelay.hasValue()) {
            lastSuccessfulResultRelay.value.lastPageIndex
        } else {
            Timber.w("Next page was requested when latest result never existed...")
            0
        }
        queryParams.accept(currentParams.copy(page = lastPage + 1))
    }

    fun observeProductSearchLifecycle(): Observable<State<ProductListResult>> = currentStateSubject
}

internal fun List<UiFilterGroup>.mapWithSelections(selectedFilters: List<Query.Filter>) = this.toList().apply {
    forEach { group -> group.filters.forEach { it.apply { if (selectedFilters.contains(it.filter)) it.isSelected = true } } }
}

internal fun List<UiFilterGroup>.toSelectedFilters() = flatMap { it.filters }.filter { it.isSelected }.map { it.filter }

data class ProductListResult(val products: List<ProductCellLayout.Model>, val filters: List<UiFilterGroup>, val totalProductCount: Int, val lastPageIndex: Int)