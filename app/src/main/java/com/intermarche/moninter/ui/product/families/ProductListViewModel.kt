package com.intermarche.moninter.ui.product.families

import com.intermarche.moninter.core.product.ProductListResult
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.core.product.addPage
import com.intermarche.moninter.core.product.applySelections
import com.intermarche.moninter.core.product.toSelectedFilters
import com.intermarche.moninter.core.update
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.removeFilter
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.mapStateWithRetry
import com.intermarche.moninter.ui.shared.views.product.combineWithShoppingCart
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.shared.views.product.filter.toUiModel
import com.jakewharton.rxrelay2.BehaviorRelay
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber
import java.util.Locale

class ProductListViewModel(private val productSearchRepository: ProductSearchRepository,
                           private val shoppingCart: ShoppingCart,
                           localPreferences: LocalPreferences,
                           private val locale: Locale,
                           private val resources: AndroidResources,
                           private val exceptionReporter: ExceptionReporter) {

    private val store = localPreferences.getDriveStore()
            ?: throw IllegalStateException("A drive store should be selected at this point !")

    /**
     * Observe the product list for the given category. Resilient to subscribe/unsubscribe, will
     * return the latest result when re-subscribing to it.
     */
    private val productListSubject = BehaviorSubject.create<State<ProductListResult>>()
    val productList: Observable<State<ProductListResult>> = productListSubject
    private var lastProductList = ProductList.EMPTY_PRODUCT_LIST

    private val queryParams = BehaviorRelay.createDefault<QueryParams>(QueryParams.INVALID).also {
        it.filter { it.isValid }
                .map { (page, filters, sort, category) ->
                    Query(categoryId = category!!.id,
                          pageIndex = page,
                          sortCriteria = sort.criteria,
                          sortOrder = sort.order,
                          filters = filters)
                }
                .switchMap { query ->
                    Timber.v("Requested $query")
                    productSearchRepository.searchProduct(store.id, query)
                            .toObservable()
                            .subscribeOn(ItmSchedulers.io())
                            .map { lastProductList.addPage(it, exceptionReporter) }
                            .doOnNext { productList -> lastProductList = productList }
                            .switchMap { productList ->
                                productList.products
                                        .combineWithShoppingCart(shoppingCart, locale, resources)
                                        .map { products ->
                                            ProductListResult(products = products,
                                                              filters = productList.filters.toUiModel(Mode.CATEGORY).applySelections(query.filters),
                                                              totalProductCount = productList.totalCount,
                                                              lastPageIndex = productList.lastPageIndex
                                            )
                                        }
                            }
                            .mapStateWithRetry(retry)
                }
                .subscribe(productListSubject)
    }

    private val retry = PublishRelay.create<Unit>()

    fun setCategory(category: ProductCategory) {
        if (category != queryParams.value.category) {
            queryParams.accept(QueryParams(category = category))
        }
    }

    fun retrySearch(): Unit = retry.accept(Unit)

    fun setSort(sort: Sort): Unit = queryParams.accept(queryParams.value.copy(sort = sort, page = 1))

    fun setFilters(filters: List<UiFilterGroup>): Unit = queryParams.accept(queryParams.value.copy(filters = filters.toSelectedFilters(), page = 1))

    fun removeFilter(filter: Query.Filter) {
        queryParams.accept(queryParams.value.copy(filters = queryParams.value.filters.removeFilter(filter), page = 1))
    }

    fun addOrUpdateShoppingCart(product: Product, newQuantity: Int): Unit = shoppingCart.update(product, newQuantity)

    fun nextPage(): Unit = queryParams.accept(queryParams.value.copy(page = lastProductList.lastPageIndex + 1))
}

private data class QueryParams(val page: Int = 1,
                               val filters: List<Query.Filter> = emptyList(),
                               val sort: Sort = Sort.DEFAULT,
                               val category: ProductCategory? = null) {

    val isValid: Boolean = category != null

    companion object {
        val INVALID = QueryParams()
    }
}
