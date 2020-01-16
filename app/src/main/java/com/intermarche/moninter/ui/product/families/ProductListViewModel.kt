package com.intermarche.moninter.ui.product.families

import android.os.Bundle
import androidx.databinding.ObservableBoolean
import com.criteo.storetailsdk.view.models.StoButterfly
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.core.product.ProductListResult
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.core.product.addPage
import com.intermarche.moninter.core.product.applySelections
import com.intermarche.moninter.core.product.toSelectedFilters
import com.intermarche.moninter.data.advertisement.AdPartner
import com.intermarche.moninter.data.advertisement.AdsFactory
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.advertisement.AdsEmplacements
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.removeFilter
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.mapStateWithRetry
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerViewModel
import com.intermarche.moninter.ui.shared.views.product.combineWithShoppingCart
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.shared.views.product.filter.toUiModel
import com.jakewharton.rxrelay2.BehaviorRelay
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber
import java.util.Locale

class ProductListViewModel(private val productSearchRepository: ProductSearchRepository,
                           override val shoppingCart: ShoppingCart,
                           private val locale: Locale,
                           private val storesManager: UserStoresManager,
                           private val resources: AndroidResources,
                           userSession: UserSession,
                           private val exceptionReporter: ExceptionReporter,
                           tagContext: TagContext,
                           val adsFactory: AdsFactory) : QuantityPickerViewModel(shoppingCart, userSession, tagContext) {

    /**
     * Observe the product list for the given category. Resilient to subscribe/unsubscribe, will
     * return the latest result when re-subscribing to it.
     */
    private val productListSubject = BehaviorSubject.create<State<ProductListResult>>()
    private val withSearchCache = ObservableBoolean(true)
    val productList: Observable<State<ProductListResult>> = productListSubject
    private var lastProductList = ProductList.EMPTY_PRODUCT_LIST

    private val queryParams = BehaviorRelay.createDefault<QueryParams>(QueryParams.INVALID).also {
        it.filter { it.isValid }
                .map { (page, filters, sort, categoryId) ->
                    Query(categoryId = categoryId,
                          pageIndex = page,
                          sortCriteria = sort.criteria,
                          sortOrder = sort.order,
                          filters = filters)
                }
                .switchMap { query ->
                    Timber.v("Requested $query")
                    storesManager.getStoreOrError()
                            .flatMap { productSearchRepository.searchProduct(it.id, query, withSearchCache.get()) }
                            .toObservable()
                            .subscribeOn(ItmSchedulers.io())
                            .map {
                                tagContext.updateSearchResult(it.totalPageCount, it.totalCount)
                                lastProductList.addPage(it, exceptionReporter)
                            }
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

    fun setCategory(categoryId: Int) {
        if (categoryId != queryParams.value.categoryId) {
            queryParams.accept(QueryParams(categoryId = categoryId))
        }
    }

    fun retrySearch(): Unit = retry.accept(Unit)

    fun setSort(sort: Sort) {
        withSearchCache.set(false)
        queryParams.accept(queryParams.value.copy(sort = sort, page = 1))
    }

    fun setFilters(filters: List<UiFilterGroup>) {
        withSearchCache.set(false)
        queryParams.accept(queryParams.value.copy(filters = filters.toSelectedFilters(), page = 1))
    }

    fun removeFilter(filter: Query.Filter) {
        withSearchCache.set(false)
        queryParams.accept(queryParams.value.copy(filters = queryParams.value.filters.removeFilter(filter), page = 1))
    }

    fun replaceProduct(newProduct: Product, oldProduct: Product, newQuantity: Int, observer: (() -> Unit)?) {
        val oldProductQuantity = shoppingCart[oldProduct.idProduit]?.quantityIncrementCount ?: 0
        shoppingCart.addProductIntoCart(newProduct, newQuantity, false, offerId = newProduct.marketPlace?.offerId, action = {
            shoppingCart.addProductIntoCart(oldProduct, -oldProductQuantity, false, observer, offerId = newProduct.marketPlace?.offerId)
        })

    }

    fun nextPage(): Unit = queryParams.accept(queryParams.value.copy(page = lastProductList.lastPageIndex + 1))

    fun loadLuckyCartBanner(pdvId: String) = adsFactory.loadBanner(AdPartner.LUCKY_CART, Bundle().apply {
        putString(AdsFactory.KEY_PDV_ID, pdvId)
        putString(AdsFactory.KEY_PAGE, AdsEmplacements.PAGE_CATEGORIES)
    })
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())


}


private data class QueryParams(val page: Int = 1,
                               val filters: List<Query.Filter> = emptyList(),
                               val sort: Sort = Sort.DEFAULT,
                               val categoryId: Int? = null) {

    val isValid: Boolean = categoryId != null

    companion object {
        val INVALID = QueryParams()
    }
}
