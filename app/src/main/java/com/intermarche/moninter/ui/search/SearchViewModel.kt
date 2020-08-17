package com.intermarche.moninter.ui.search

import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.core.product.ProductListResult
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.core.product.addPage
import com.intermarche.moninter.core.product.applySelections
import com.intermarche.moninter.core.product.toSelectedFilters
import com.intermarche.moninter.domain.NetworkInfo
import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.removeFilter
import com.intermarche.moninter.domain.store.shop.GetHomeGalleriesInteractor
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.home.view.HomeGalleryViewModel
import com.intermarche.moninter.ui.mapStateWithRetry
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.logic.observeSearchAvailability
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.intermarche.moninter.ui.shared.views.product.combineWithShoppingCart
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.shared.views.product.filter.toUiModel
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import java.util.Locale
import kotlin.math.max

class SearchViewModel(private val networkInfoStream: NetworkInfoStream,
                      private val productSearchRepository: ProductSearchRepository,
                      override val shoppingCart: ShoppingCart,
                      private val storesManager: UserStoresManager,
                      private val locale: Locale,
                      private val resources: AndroidResources,
                      private val exceptionReporter: ExceptionReporter,
                      userSession: UserSession,
                      tagContext: TagContext,
                      private val getHomeGalleriesInteractor: GetHomeGalleriesInteractor) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext) {

    /**
     * Observe the product list for the given category. Resilient to subscribe/unsubscribe, will
     * return the latest result when re-subscribing to it.
     */
    private val searchResultsSubject = BehaviorSubject.create<State<ProductListResult>>()
    val searchResults: Observable<State<ProductListResult>> = searchResultsSubject
    private var lastResults = ProductList.EMPTY_PRODUCT_LIST
    private val withSearchCache = ObservableBoolean(true)

    private val queryParams = BehaviorSubject.createDefault<QueryParams>(QueryParams.INVALID)
            .also { inputQuery ->
                inputQuery.filter { it.isValid }
                        .map { query ->
                            Query(text = query.searchText,
                                  pageIndex = query.page,
                                  sortCriteria = query.sort.criteria,
                                  sortOrder = query.sort.order,
                                  filters = query.filters,
                                  totalPages = query.totalPages)
                        }
                        .switchMap { query ->
                            storesManager.getStoreOrError().flatMap {
                                productSearchRepository.searchProduct(it.id, query, withSearchCache.get())
                            }.toObservable()
                                    .subscribeOn(ItmSchedulers.io())
                                    .map {
                                        if (it.lastPageIndex <= it.totalPageCount) {
                                            tagContext.updateSearchResult(totalPageNumber = it.lastPageIndex, totalResult = it.totalCount)
                                            lastResults.addPage(it, exceptionReporter)
                                        } else {
                                            ProductList.EMPTY_PRODUCT_LIST
                                        }
                                    }
                                    .doOnNext { productList -> lastResults = productList }
                                    .switchMap { productList ->
                                        productList.products
                                                .combineWithShoppingCart(shoppingCart, locale, resources)
                                                .map { products ->
                                                    ProductListResult(products = products,
                                                                      filters = productList.filters.toUiModel(Mode.SEARCH)
                                                                              .applySelections(query.filters),
                                                                      totalProductCount = productList.totalCount,
                                                                      lastPageIndex = productList.lastPageIndex,
                                                                      recalculatedTotalItemCount = if (products.isEmpty()) 0 else productList.totalPageCount * productList.itemsByPage - (productList.itemsByPage - 1))
                                                }
                                    }
                                    .mapStateWithRetry(retry)
                        }
                        .subscribe(searchResultsSubject)
            }

    private val retry = PublishRelay.create<Unit>()

    val galleries by lazy {
        HomeGalleryViewModel(getHomeGalleriesInteractor)
    }

    val emptyResultText = ObservableString("")

    var onShelvesClick = MutableLiveData<Unit>()

    fun goToShelves() {
        onShelvesClick.value = Unit
    }

    fun observeNetworkInfo(): Single<NetworkInfo> = networkInfoStream.observeNetworkInfo().firstOrError()

    fun retrySearch(): Unit = retry.accept(Unit)

    fun setSearchQuery(query: String,
                       filters: List<Query.Filter>) {
        queryParams.apply {
            onNext(value.copy(page = 1,
                              searchText = query,
                              filters = filters,
                              totalPages = max(lastResults.totalPageCount, 1)))
        }
    }

    //TODO test
    fun observeFiltersForQuery(query: String, filters: List<Int>): Single<List<Query.Filter>> {

        return storesManager.getStoreOrError()
                .flatMap {
                    productSearchRepository.searchProduct(it.id, Query(query))
                }
                .subscribeOn(ItmSchedulers.io())
                .map { it.filters.filter { filter -> filters.contains(filter.id) } }
    }

    fun setSort(sort: Sort) {
        withSearchCache.set(false)
        queryParams.onNext(queryParams.value.copy(sort = sort, page = 1, totalPages = max(lastResults.totalPageCount, 1)))
    }

    fun getShoppingCartItem(ean13: String): ShoppingCart.Item? = shoppingCart[ean13]
    fun getMKPCartItem(idPdrouct: String, offerId: String): ShoppingCart.Item? = shoppingCart[idPdrouct, offerId]
    fun observeShoppingCart() = observeShoppingCartForToolbar(storesManager, shoppingCart)

    fun nextPage(): Unit = queryParams.onNext(queryParams.value.copy(page = lastResults.lastPageIndex + 1, totalPages = max(lastResults.totalPageCount, 1)))

    fun setFilters(filters: List<UiFilterGroup>) {
        withSearchCache.set(false)
        queryParams.onNext(queryParams.value.copy(filters = filters.toSelectedFilters(), page = 1, totalPages = max(lastResults.totalPageCount, 1)))
    }

    fun removeFilter(filter: Query.Filter) {
        withSearchCache.set(false)
        queryParams.onNext(queryParams.value.copy(filters = queryParams.value.filters.removeFilter(filter), page = 1, totalPages = max(lastResults.totalPageCount, 1)))
    }

    fun observeEcommerceAvailability() = observeSearchAvailability(storesManager)
}

data class QueryParams(val page: Int = 1,
                       val filters: List<Query.Filter> = emptyList(),
                       val sort: Sort = Sort.DEFAULT,
                       val searchText: String = "",
                       val totalPages: Int = 1) {

    val isValid: Boolean = searchText.isNotEmpty() && page <= totalPages

    companion object {
        val INVALID = QueryParams()
    }
}
