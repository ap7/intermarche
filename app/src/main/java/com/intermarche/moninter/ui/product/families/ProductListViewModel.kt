package com.intermarche.moninter.ui.product.families

import com.intermarche.moninter.core.product.ProductQueryParameters
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.core.update
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.combineWithShoppingCart
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.shared.views.product.filter.toUiModel
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.functions.BiFunction
import io.reactivex.rxkotlin.Observables
import java.util.Locale

class ProductListViewModel(private val productSearchRepository: ProductSearchRepository,
                           private val shoppingCart: ShoppingCart,
                           localPreferences: LocalPreferences,
                           private val locale: Locale) {

    private val queryParams = ProductQueryParameters(localPreferences)
    private val errorsRelay = PublishRelay.create<Throwable>()

    fun observeProductList(category: ProductCategory, scheduler: Scheduler = ItmSchedulers.io()): Observable<Pair<List<ProductCellLayout.Model>, List<UiFilterGroup>>> {
        return Observables.combineLatest(queryParams.observePagination(),
                                         queryParams.observeSort(),
                                         queryParams.observeFilters(),
                                         queryParams.observeStore()) { page, sort, filters, storeId ->
            Pair(filters,
                 Query(storeId = storeId,
                       categoryId = category.id,
                       pageIndex = page,
                       sortCriteria = sort.criteria,
                       sortOrder = sort.order,
                       filters = filters))
        }
                .switchMap { (filters, query) ->
                    productSearchRepository.searchProduct(query).toObservable()
                            .subscribeOn(scheduler)
                            .doOnError { errorsRelay.accept(it) }
                            .retryWhen { errors ->
                                errors.zipWith(queryParams.observeRetry(), BiFunction<Throwable, Int, Throwable> { error, _ -> error })
                            }
                            .map { Pair(filters, it) }
                }
                .switchMap { (currentFilters, productList) ->
                    productList.products.combineWithShoppingCart(shoppingCart, locale)
                            .map { products ->
                                Pair(products,
                                     productList.filters.toUiModel(Mode.CATEGORY).mapWithSelections(currentFilters)
                                )
                            }
                }
    }

    fun retrySearch(): Unit = queryParams.retry()

    fun setSort(sort: Sort): Unit = queryParams.setSort(sort)

    fun setFilters(filters: List<UiFilterGroup>) {
        queryParams.setFilters(filters.toSelectedFilters())
    }

    fun observeErrors(): Observable<Throwable> = errorsRelay

    fun addOrUpdateShoppingCart(product: Product, newQuantity: Int): Unit = shoppingCart.update(product, newQuantity)
}

internal fun List<UiFilterGroup>.mapWithSelections(selectedFilters: List<Query.Filter>) = this.toList().apply {
    forEach { group -> group.filters.forEach { it.apply { if (selectedFilters.contains(it.filter)) it.isSelected = true } } }
}

internal fun List<UiFilterGroup>.toSelectedFilters() = flatMap { it.filters }.filter { it.isSelected }.map { it.filter }
