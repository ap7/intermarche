package com.intermarche.moninter.ui.store.shop

import com.intermarche.moninter.core.product.ProductQueryParameters
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.core.update
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.shop.GetProductsByCategoryUseCase
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.mapStateWithRetry
import com.intermarche.moninter.ui.product.families.ProductListResult
import com.intermarche.moninter.ui.product.families.mapWithSelections
import com.intermarche.moninter.ui.product.families.toSelectedFilters
import com.intermarche.moninter.ui.shared.views.product.combineWithShoppingCart
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.shared.views.product.filter.toUiModel
import com.jakewharton.rxrelay2.BehaviorRelay
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Scheduler
import java.util.Locale

class ProductListViewModel(private val productsByCategoryUseCase: GetProductsByCategoryUseCase,
                           private val shoppingCart: ShoppingCart,
                           private val locale: Locale,
                           private val resources: AndroidResources,
                           private val exceptionReporter: ExceptionReporter) {

    private val retry = PublishRelay.create<Unit>()
    private val queryParams = BehaviorRelay.createDefault<ProductQueryParameters>(ProductQueryParameters())
    private var lastProductList = ProductList.EMPTY_PRODUCT_LIST


    /**
     * Observe the product list for the given category. Resilient to subscribe/unsubscribe, will
     * return the latest result when re-subscribing to it.
     */
    fun observeProductList(shop: Shop,
                           categoryId: String,
                           scheduler: Scheduler = ItmSchedulers.io()): Observable<State<ProductListResult>> {
        return queryParams
                .map { it.toQuery(shop.shopId, categoryId) }
                .switchMap { query ->
                    productsByCategoryUseCase.execute(shop, query)
                            .toObservable()
                            .subscribeOn(scheduler)
                            .map { lastProductList.addPage(it) }
                            .doOnNext { productList -> lastProductList = productList }
                            .switchMap { productList ->
                                productList.products
                                        .combineWithShoppingCart(shoppingCart, locale, resources)
                                        .map { products ->
                                            ProductListResult(products = products,
                                                              filters = productList.filters.toUiModel(Mode.CATEGORY).mapWithSelections(query.filters),
                                                              totalProductCount = productList.totalCount,
                                                              lastPageIndex = productList.lastPageIndex
                                            )
                                        }
                            }
                            .mapStateWithRetry(retry)
                }
    }

    fun setSort(sort: Sort) {
        queryParams.accept(queryParams.value.sort(sort))
    }

    fun setFilters(filters: List<UiFilterGroup>) {
        queryParams.accept(queryParams.value.filters(filters.toSelectedFilters()))
    }

    fun retry() {
        retry.accept(Unit)
    }

    fun nextPage() {
        queryParams.accept(queryParams.value.copy(page = lastProductList.lastPageIndex + 1))
    }

    fun addOrUpdateShoppingCart(product: Product, newQuantity: Int): Unit = shoppingCart.update(product, newQuantity)

    private fun ProductList.addPage(newPage: ProductList): ProductList {
        val (_, previousPageIndex, _, previousProducts, _) = this
        val (_, newPageIndex, _, newProducts, _) = newPage

        return when (newPageIndex) {
            1 -> newPage
            previousPageIndex + 1 -> newPage.copy(products = previousProducts + newProducts)
            else -> {
                exceptionReporter.reportError("Shop.ProductListViewModel :: Paging problem, requested $newPageIndex when previous page was $previousPageIndex. Query = ${queryParams.value}")
                if (this == ProductList.EMPTY_PRODUCT_LIST) newPage else this
            }
        }
    }
}


private fun ProductQueryParameters.sort(sort: Sort) = copy(sort = sort,
                                                           page = 1)

private fun ProductQueryParameters.nextPage() = copy(page = page + 1)

private fun ProductQueryParameters.filters(filters: List<Query.Filter>) = copy(filters = filters,
                                                                               page = 1)

private fun ProductQueryParameters.toQuery(shopId: String,
                                           categoryId: String) = Query(shopCategory = Query.ShopCategory(shopId, categoryId),
                                                                       pageIndex = page,
                                                                       filters = filters,
                                                                       sortCriteria = sort.criteria,
                                                                       sortOrder = sort.order)

