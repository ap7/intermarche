package com.intermarche.moninter.ui.productList

import android.os.Bundle
import androidx.annotation.VisibleForTesting
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.core.product.*
import com.intermarche.moninter.data.advertisement.AdPartner.LUCKY_CART
import com.intermarche.moninter.data.advertisement.AdsFactory
import com.intermarche.moninter.data.advertisement.Banner
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.advertisement.AdsEmplacements
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.domain.store.shop.BaseProductListRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.mapStateWithRetry
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.views.product.combineWithShoppingCart
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.shared.views.product.filter.toUiModel
import com.jakewharton.rxrelay2.BehaviorRelay
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber
import java.util.*

open class BaseViewModelProductList(productListRepository: BaseProductListRepository,
                                    override val shoppingCart: ShoppingCart,
                                    private val locale: Locale,
                                    private val resources: AndroidResources,
                                    private val exceptionReporter: ExceptionReporter,
                                    userSession: UserSession,
                                    tagContext: TagContext,
                                    private val storesManager: UserStoresManager,
                                    val adsFactory: AdsFactory?,
                                    val modeFilter: Mode,
                                    override val remoteParamsUseCase: RemoteParamsUseCase? = null) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext = tagContext, remoteParamsUseCase = remoteParamsUseCase) {
    /**
     * Observe the product list for the given category. Resilient to subscribe/unsubscribe, will
     * return the latest result when re-subscribing to it.
     */

    private val withSearchCache = ObservableBoolean(true)

    var selectedFilters = mutableSetOf<Query.Filter>()

    var allFilters: List<Query.Filter>? = null

    val filtersFabState = MutableLiveData<Pair<Int, Boolean>>(0 to true)

    val totalProductsCount = MutableLiveData<Int>()

    @VisibleForTesting
    val productListSubject = BehaviorSubject.create<State<ProductListResult>>()
    val productList: Observable<State<ProductListResult>> = productListSubject
    protected var lastProductList = ProductList.EMPTY_PRODUCT_LIST
    private val retry = PublishRelay.create<Unit>()

    /** True if this is a product list in a shop, false if it is in a regular category */
    protected var isShop = false

    open fun onProductListUpdated(productList: ProductList): ProductList {
        return lastProductList.addPage(productList, exceptionReporter)
    }


    protected val queryParams: BehaviorRelay<QueryParams> = BehaviorRelay.createDefault<QueryParams>(InValidQueryParams()).also { queryRelay ->
        queryRelay.filter { it.isValid }
                .map { it.toQuery() }
                .switchMap { query ->
                    storesManager.getStoreOrError().flatMap {
                        productListRepository.getProductByQuery(it.id, query, withCache = withSearchCache.get())
                    }
                            .toObservable()
                            .subscribeOn(ItmSchedulers.io())
                            .map {
                                onProductListUpdated(it)
                            }
                            .doOnNext { productList -> lastProductList = productList }
                            .switchMap { productList ->
                                productList.products
                                        .combineWithShoppingCart(shoppingCart, locale, resources)
                                        .map { products ->
                                            allFilters = if (allFilters == null) {
                                                productList.filters
                                            } else {
                                                allFilters?.map { filter ->
                                                    val productCount = productList.filters
                                                        .firstOrNull { filter.id == it.id }
                                                        ?.productCount ?: 0
                                                        filter.copy(productCount = productCount)
                                                    }
                                            }
                                            // Clear selected filters which becomes unavailables with the current selection.
                                            selectedFilters = productList.filters.filter { it in selectedFilters }.toMutableSet()
                                            val selectedFiltersCount = if (productList.filters.isEmpty()) -1
                                                else selectedFilters.size
                                            filtersFabState.postValue(selectedFiltersCount to (filtersFabState.value?.second?: true))
                                            totalProductsCount.postValue(productList.totalCount)
                                            ProductListResult(products = products,
                                                    filters = productList.filters.toUiModel(modeFilter).applySelections(query.filters),
                                                    availableFilters = productList.filters,
                                                    totalProductCount = productList.totalCount,
                                                    lastPageIndex = productList.lastPageIndex,
                                                    containsAlcohol = productList.containsAlcohol,
                                                    totPageCount = productList.totalPageCount
                                            )
                                        }
                            }
                            .mapStateWithRetry(retry)
                }
                .doOnError { Timber.e(it)}
                .subscribe(productListSubject)
    }


    fun setCategory(shopId: String,
                    categoryId: String) {
        isShop = true
        var currentQueryParams = queryParams.value
        if (currentQueryParams is InValidQueryParams) {
            currentQueryParams = QueryParamsShop(shopId = shopId, categoryId = categoryId)
        } else {
            if (currentQueryParams is QueryParamsShop) {
                if (shopId == currentQueryParams.shopId && categoryId == currentQueryParams.categoryId) return
                currentQueryParams.shopId = shopId
                currentQueryParams.categoryId = categoryId
            }
        }
        queryParams.accept(currentQueryParams)
    }

    fun setCategory(categoryId: Int) {
        isShop = false
        var currentQueryParams = queryParams.value
        if (currentQueryParams is InValidQueryParams) {
            currentQueryParams = QueryParamsProducts(categoryId = categoryId)
            queryParams.accept(currentQueryParams)
        } else {
            if (currentQueryParams is QueryParamsProducts && categoryId != currentQueryParams.categoryId) {
                currentQueryParams.categoryId = categoryId
                queryParams.accept(currentQueryParams)
            } else {
                return
            }
        }

    }

    fun setSearchQuery(query: String) {
        isShop = false
        var currentQueryParams = queryParams.value
        if (currentQueryParams is InValidQueryParams) {
            currentQueryParams = QueryParamsSearch(searchText = query)
            queryParams.accept(currentQueryParams)
        } else {
            if (currentQueryParams is QueryParamsSearch && query != currentQueryParams.searchText) {
                currentQueryParams.searchText = query
                queryParams.accept(currentQueryParams)
            } else {
                return
            }
        }
    }


    fun setSort(sort: Sort) {
        withSearchCache.set(false)
        val currentQueryParams = queryParams.value
        currentQueryParams.sort = sort
        currentQueryParams.page = 1

        queryParams.accept(currentQueryParams)
    }

    fun setFilters(filters: List<UiFilterGroup>): Unit {
        selectedFilters = filters.toSelectedFilters().toMutableSet()
        updateFilters()
    }

    fun updateFilters() {
        withSearchCache.set(false)

        val currentQueryParams = queryParams.value
        currentQueryParams.page = 1
        currentQueryParams.filters = selectedFilters.toList()

        queryParams.accept(currentQueryParams)
    }

    fun toggleFilter(filter: Query.Filter, selected: Boolean) {
        if (selected) {
            selectedFilters.add(filter)
        } else {
            selectedFilters.remove(filter)
        }
        updateFilters()
    }

    fun clearFilters() {
        selectedFilters.clear()
        updateFilters()
    }

    fun retry(): Unit = retry.accept(Unit)

    fun nextPage() {
        val currentQueryParams = queryParams.value
        currentQueryParams.page = lastProductList.lastPageIndex + 1
        queryParams.accept(currentQueryParams)
    }

    fun removeFilter(filter: Query.Filter) {
        selectedFilters.remove(filter)
        updateFilters()
    }

    fun onFiltersFabExpanded(expanded: Boolean) {
        filtersFabState.value = (filtersFabState.value?.first?: 0) to expanded
    }

    fun loadLuckyCartBanner(pdvId: String): Single<Banner> = adsFactory?.loadBanner(LUCKY_CART, Bundle().apply {
        putString(AdsFactory.KEY_PDV_ID, pdvId)
        putString(AdsFactory.KEY_PAGE,
                if (isShop) AdsEmplacements.PAGE_PROMOTIONS else AdsEmplacements.PAGE_CATEGORIES)
    })?.subscribeOn(ItmSchedulers.io())?.observeOn(ItmSchedulers.mainThread())
            ?: Single.error(Throwable("Lucky not need here"))
}
