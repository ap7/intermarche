package com.intermarche.moninter.ui.product.families

import com.intermarche.moninter.core.product.ProductQueryParameters
import com.intermarche.moninter.core.update
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ProductRepository
import com.intermarche.moninter.domain.product.SortOrder
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.map
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.functions.BiFunction
import io.reactivex.rxkotlin.Observables
import java.util.Locale

class ProductListViewModel(private val productRepository: ProductRepository,
                           private val shoppingCart: ShoppingCart,
                           localPreferences: LocalPreferences,
                           private val locale: Locale) {

    private val queryParams = ProductQueryParameters(localPreferences)
    private val errorsRelay = PublishRelay.create<Throwable>()

    fun observeProductList(category: ProductCategory, scheduler: Scheduler = ItmSchedulers.io()): Observable<List<ProductCellLayout.Model>> {
        return Observables.combineLatest(queryParams.observePagination(),
                                         queryParams.observeSortOrder(),
                                         queryParams.observeStore()) { page, sortOrder, storeId -> ProductRepository.Query(storeId, category.name, page, sortOrder) }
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

    fun setSortOrder(sortOrder: SortOrder): Unit = queryParams.setSortOrder(sortOrder)

    fun observeErrors(): Observable<Throwable> = errorsRelay

    fun addOrUpdateShoppingCart(product: Product, newQuantity: Int): Unit = shoppingCart.update(product, newQuantity)
}
