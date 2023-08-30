package com.intermarche.moninter.ui.productList

import androidx.annotation.VisibleForTesting
import androidx.annotation.WorkerThread
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.core.analytics.TagContext
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.core.product.ProductListResult
import com.intermarche.moninter.core.product.addPage
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.advertisement.LuckyCartPageType
import com.intermarche.moninter.domain.advertisement.LuckyCartPageType.PAGE_CATEGORIES
import com.intermarche.moninter.domain.advertisement.LuckyCartPageType.PAGE_SHOP
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.endcap.EndCapUseCase
import com.intermarche.moninter.domain.product.FiltrableProductListUseCase
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ProductsFilters
import com.intermarche.moninter.domain.product.Sort
import com.intermarche.moninter.domain.product.category.ContributionTile.Type.LIST
import com.intermarche.moninter.domain.product.category.MKP_UNIVERSE_ID
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.FilterState.ENABLED
import com.intermarche.moninter.domain.product.search.canFetchEndCapProducts
import com.intermarche.moninter.domain.store.shop.BaseProductListRepository
import com.intermarche.moninter.domain.store.shop.GetShopUseCase
import com.intermarche.moninter.domain.store.shop.isPromotionsById
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.utils.RequestState
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.AppVariantConfig
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.consent.Vendors
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.mapStateWithRetry
import com.intermarche.moninter.ui.product.productcell.WineProposalUiData
import com.intermarche.moninter.ui.product.shelves.view.ContributionTileUi
import com.intermarche.moninter.ui.product.shelves.view.resolveRedirectUri
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.views.product.combineWithShoppingCart
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import com.intermarche.moninter.ui.shared.views.product.filter.Mode.Category
import com.intermarche.moninter.ui.shared.views.product.filter.RefineFABState
import com.intermarche.moninter.ui.wine.WinePartnerProvider
import com.intermarche.moninter.ui.wine.WineProposalFatalException
import com.intermarche.moninter.ui.wine.mapToUi
import com.jakewharton.rxrelay2.BehaviorRelay
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.rxkotlin.subscribeBy
import io.reactivex.subjects.BehaviorSubject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.Locale

@Suppress("LongParameterList", "TooManyFunctions")
open class BaseViewModelProductList(
    productListRepository: BaseProductListRepository,
    val shoppingCart: ShoppingCart,
    private val locale: Locale,
    private val resources: AndroidResources,
    private val exceptionReporter: ExceptionReporter,
    val userSession: UserSession,
    tagContext: TagContext,
    private val storesManager: UserStoresManager,
    val luckyCartUseCase: LuckyCartUseCase,
    initialFilterMode: Mode,
    open val localPreferences: LocalPreferences,
    private val tagManager: TagManager,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val getShopUseCase: GetShopUseCase,
    private val consentManager: ConsentManager,
    private val endCapUseCase: EndCapUseCase? = null,
    private val winePartnerProvider: WinePartnerProvider? = null,
) : QuantityUpdateViewModel(quantityUpdateUseCase, tagContext), FiltrableProductListUseCase {
    /**
     * Observe the product list for the given category. Resilient to subscribe/unsubscribe, will
     * return the latest result when re-subscribing to it.
     */

    var modeFilter: Mode
        private set

    private val withSearchCache = ObservableBoolean(true)

    val filtersFabState = MutableLiveData<RefineFABState>(RefineFABState.NoRefine)

    val totalProductsCount = MutableLiveData<Int>()
    val resetListState = MutableLiveData<Unit>()

    @VisibleForTesting
    val productListSubject = BehaviorSubject.create<State<ProductListResult>>()
    val productList: Observable<State<ProductListResult>> = productListSubject
    protected var lastProductList = ProductList.EMPTY_PRODUCT_LIST
    private val retry = PublishRelay.create<Unit>()
    private val compositeDisposable by lazy { CompositeDisposable() }
    var shouldResetRecyclerPosition = false

    private val _endCapProductsFlow = MutableStateFlow<List<Product>>(emptyList())
    val endCapProductsFlow: StateFlow<List<Product>> = _endCapProductsFlow

    private val _contributionTilesState = MutableStateFlow<List<ContributionTileUi>>(emptyList())
    val contributionTilesStateFlow: StateFlow<List<ContributionTileUi>> = _contributionTilesState

    protected val wineProposalMutableState = MutableStateFlow<WineProposalUiData?>(null)
    val wineProposalState: StateFlow<WineProposalUiData?> = wineProposalMutableState

    companion object {
        private const val FIRST_TWO_EAN: Int = 2
        private const val MIN_PRODUCTS_TO_SHOW_FILTER = 2
        private const val MAX_EDITORIAL_LIST_TILE_COUNT = 2
    }

    override val isSortable: Boolean = true
    override val userSelectedFilters: MutableList<Query.Filter> = mutableListOf()
    override var forceUpdate: Boolean = false

    override var filters: List<Query.Filter> = emptyList()
    override var currentSort = Sort.DEFAULT
    override val filtersState = productListSubject.map {
        when (it) {
            is State.Success -> RequestState.Success(
                ProductsFilters(
                    filters = it.data.filters,
                    totalProductCount = it.data.totalProductCount,
                ),
            )

            is State.Loading -> RequestState.Loading()
            is State.Error -> RequestState.Error(it.throwable)
        }
    }

    /** True if this is a product list in a shop, false if it is in a regular category */
    protected var isShop = false
    private var initialAutoSelectedFiltersIds: MutableList<String> = mutableListOf()

    open fun onProductListUpdated(productList: ProductList): ProductList {
        return lastProductList.addPage(productList, exceptionReporter)
    }

    protected val queryParams: BehaviorRelay<QueryParams> =
        BehaviorRelay.createDefault<QueryParams>(InValidQueryParams()).also { queryRelay ->
            compositeDisposable += queryRelay.filter { it.isValid }.flatMap { queryParams ->
                Observable.fromCallable {
                    getOnlyItmProductOptin()
                }.map {
                    Pair(queryParams.toQuery(it), it)
                }
            }.subscribeOn(ItmSchedulers.io()).switchMap { pair ->
                val query = pair.first
                val itmOnly = pair.second
                storesManager.getStoreOrError().flatMap { store ->
                    productListRepository.getProductByQuery(
                        store.id,
                        query = query,
                        withCache = withSearchCache.get(),
                    ).flatMap { productList ->
                        val isValid = query.canFetchEndCapProducts()
                        if (isValid && endCapUseCase != null) {
                            endCapUseCase.getEndCapProducts(
                                storeId = store.id,
                                familyId = query.categoryId as Int,
                                eans = productList.products.take(FIRST_TWO_EAN)
                                    .mapNotNull { it.ean13 },
                            ).onErrorReturn { emptyList() }.map { products ->
                                _endCapProductsFlow.update { products }
                                productList
                            }
                        } else {
                            Single.just(productList)
                        }
                    }
                }.toObservable().subscribeOn(ItmSchedulers.io()).map { productList ->
                    if (query.pageIndex == 1) {
                        updateContributionsTiles(productList)
                    }
                    tagManager.tagProductList(
                        productList.products,
                        lastProductList.totalPageCount,
                        shoppingCart,
                    )
                    onProductListUpdated(productList = productList)
                }.doOnNext { productList -> lastProductList = productList }
                    .switchMap { productList ->
                        productList.products.combineWithShoppingCart(
                            shoppingCart,
                            locale,
                            resources,
                        ).map { products ->
                            filters = if (filters.isEmpty()) {
                                productList.filters.map {
                                    it.copy(state = Query.FilterState.ENABLED)
                                }
                            } else {
                                updateFiltersWithResponse(productList.filters)
                            }
                            // handle preselection filter
                            if (initialAutoSelectedFiltersIds.isNotEmpty() && userSelectedFilters.isEmpty()) {
                                filters.filter {
                                    it.id in initialAutoSelectedFiltersIds
                                }.takeIf { it.isNotEmpty() }?.map { it.copy(state = ENABLED) }
                                    ?.let {
                                        userSelectedFilters.addAll(it)
                                        initialAutoSelectedFiltersIds.clear()
                                        prepareUiStateAndStartFilterUpdate()
                                    }
                            }

                            // Clear selected filters which becomes unavailables with the current selection.
                            val selectedFiltersCount =
                                filters.count { it.state == Query.FilterState.SELECTED } + if (itmOnly) 1 else 0
                            val showFilter = if (selectedFiltersCount > 0) {
                                true
                            } else {
                                productList.size > MIN_PRODUCTS_TO_SHOW_FILTER
                            }
                            val refineState = if (!showFilter) {
                                RefineFABState.NoRefine
                            } else {
                                RefineFABState.RefineAvailable(
                                    selectedFiltersCount,
                                    (filtersFabState.value as? RefineFABState.RefineAvailable)?.expanded
                                        ?: true,
                                )
                            }
                            filtersFabState.postValue(refineState)
                            totalProductsCount.postValue(productList.totalCount)

                            ProductListResult(
                                products = products,
                                filters = filters,
                                totalProductCount = productList.totalCount,
                                lastPageIndex = productList.lastPageIndex,
                                containsAlcohol = productList.containsAlcohol,
                                totPageCount = productList.totalPageCount,
                                redirectionShopId = productList.redirectionShopId,
                            )
                        }
                    }.flatMap {
                        handleShopRedirection(it)
                    }.mapStateWithRetry(retry)
            }.doOnError { Timber.e(it) }.subscribeBy(
                onError = productListSubject::onError,
                onNext = productListSubject::onNext,
                onComplete = productListSubject::onComplete,
            )
        }

    private fun updateContributionsTiles(productList: ProductList) {
        val listTile = productList.contributionTiles.filter {
            it.type == LIST
        }.mapNotNull { tile ->
            tile.medias.firstOrNull()?.let { contributionMedia ->
                contributionMedia.resolveRedirectUri()?.let { uri ->
                    ContributionTileUi(
                        imageUrl = contributionMedia.imageUrl,
                        uri = uri,
                        trackingLabel = tile.label,
                        type = tile.type,
                    )
                }
            }
        }.take(MAX_EDITORIAL_LIST_TILE_COUNT)
        _contributionTilesState.update { listTile }
    }

    init {
        modeFilter = initialFilterMode
    }

    private fun handleShopRedirection(productListResult: ProductListResult): Observable<ProductListResult> {
        return productListResult.redirectionShopId?.let {
            getShopUseCase.execute(it, null).map { shop ->
                if (shop.defaultCategoryProducts.isNotEmpty()) {
                    productListResult.copy(
                        redirectionShop = shop,
                    )
                } else {
                    productListResult.copy(
                        products = emptyList(),
                        redirectionShop = null,
                        redirectionShopId = null,
                    )
                }
            }.onErrorReturn {
                productListResult.copy(
                    products = emptyList(),
                    redirectionShop = null,
                    redirectionShopId = null,
                )
            }.toObservable()
        } ?: Observable.just(productListResult)
    }

    fun setCategory(
        shopId: String,
        categoryId: String,
    ) {
        isShop = true
        val filterMode = modeFilter
        if (filterMode is Category) {
            modeFilter = filterMode.copy(showItmOnlyProductFilter = false)
        }
        var currentQueryParams = queryParams.value
        if (currentQueryParams is InValidQueryParams) {
            currentQueryParams = QueryParamsShop(
                shopId = shopId,
                categoryId = categoryId,
            )
        } else {
            if (currentQueryParams is QueryParamsShop) {
                if (shopId == currentQueryParams.shopId && categoryId == currentQueryParams.categoryId) {
                    return
                }
                currentQueryParams.shopId = shopId
                currentQueryParams.categoryId = categoryId
            }
        }
        queryParams.accept(currentQueryParams)
    }

    fun setCategory(
        categoryId: Int,
        universeId: Int? = null,
        autoSelectedFilterIds: List<String> = emptyList(),
    ) {
        val filterMode = modeFilter
        if (filterMode is Category && universeId == MKP_UNIVERSE_ID) {
            modeFilter = filterMode.copy(showItmOnlyProductFilter = false)
        }
        isShop = false
        var currentQueryParams = queryParams.value
        if (currentQueryParams is InValidQueryParams) {
            currentQueryParams = QueryParamsProducts(
                categoryId = categoryId,
            )
            initialAutoSelectedFiltersIds.apply {
                clear()
                addAll(autoSelectedFilterIds)
            }
            queryParams.accept(currentQueryParams)
        }
    }

    fun setSearchQuery(query: String) {
        isShop = false
        var currentQueryParams = queryParams.value
        if (currentQueryParams is InValidQueryParams) {
            currentQueryParams = QueryParamsSearch(
                searchText = query,
            )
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

    override fun setSort(sort: Sort) {
        shouldResetRecyclerPosition = true
        resetListState.postValue(Unit)
        currentSort = sort
        withSearchCache.set(false)
        val currentQueryParams = queryParams.value
        currentQueryParams.sort = sort
        currentQueryParams.page = 1
        queryParams.accept(currentQueryParams)
        // Track Interaction sort
        tagManager.tagInteractionSort(sort)
    }

    override fun updateFilters(): Completable {
        prepareUiStateAndStartFilterUpdate()
        return Completable.complete()
    }

    private fun prepareUiStateAndStartFilterUpdate() {
        shouldResetRecyclerPosition = true
        resetListState.postValue(Unit)
        withSearchCache.set(false)
        val currentQueryParams = queryParams.value
        currentQueryParams.page = 1
        currentQueryParams.filters = getCurrentSelectedFilters()
        queryParams.accept(currentQueryParams)
    }

    override fun clearFilterAndSort(): Completable {
        shouldResetRecyclerPosition = true
        resetListState.postValue(Unit)
        withSearchCache.set(false)
        val currentQueryParams = queryParams.value
        currentQueryParams.page = 1
        currentQueryParams.filters = emptyList()
        currentQueryParams.sort = currentSort
        queryParams.accept(currentQueryParams)
        return Completable.complete()
    }

    override fun toggleOnlyItmProductsOptin(onlyItmProducts: Boolean) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                saveOnlyItmProductOptin(optin = onlyItmProducts)
                tagManager.sendOptinItmProductOnly(onlyItmProducts)
            }
            shouldResetRecyclerPosition = true
            resetListState.postValue(Unit)
            val currentQueryParams = queryParams.value
            currentQueryParams.page = 1
            queryParams.accept(currentQueryParams)
        }
    }

    override fun retry(): Completable {
        retry.accept(Unit)
        return Completable.complete()
    }

    fun nextPage() {
        val currentQueryParams = queryParams.value
        currentQueryParams.page = lastProductList.lastPageIndex + 1
        queryParams.accept(currentQueryParams)
    }

    fun removeFilter(filter: Query.Filter) {
        toggleFilter(filter)
    }

    fun removeFlashSaleFromShoppingCart(productId: String) =
        viewModelScope.launch(backgroundDispatcher) {
            quantityUpdateUseCase.removeItemFromCart(productId)
        }

    fun onFiltersFabExpanded(expanded: Boolean) {
        val currentState = filtersFabState.value ?: RefineFABState.NoRefine
        when (currentState) {
            is RefineFABState.RefineAvailable -> {
                filtersFabState.value = currentState.copy(expanded = expanded)
            }

            is RefineFABState.NoRefine -> Unit
        }
    }

    open fun loadLuckyCartBanner(categoryId: String): Single<LuckyCartAd> {
        val pair = if (isShop) {
            if (isPromotionsById(categoryId)) {
                Pair(
                    LuckyCartPageType.PAGE_DISCOUNT,
                    null,
                )
            } else {
                Pair(PAGE_SHOP, categoryId)
            }
        } else {
            Pair(PAGE_CATEGORIES, categoryId)
        }
        return luckyCartUseCase.getLuckyCartAd(
            pair.first,
            pair.second,
            consent = consentManager.checkVendor(Vendors.LUCKY_CART),
        )
    }

    @WorkerThread
    fun getOnlyItmProductOptin() =
        modeFilter.showItmOnlyProductFilter &&
            localPreferences.getOnlyItmProductOptin() && AppVariantConfig.isMkpEnabled

    @WorkerThread
    fun saveOnlyItmProductOptin(optin: Boolean) = localPreferences.saveOnlyItmProductOptin(optin)

    open fun updateWineProposalConfiguration(config: WineProposalConfig) {
        viewModelScope.launch(backgroundDispatcher) {
            if (winePartnerProvider == null) {
                exceptionReporter.reportException(
                    WineProposalFatalException("WineProposal update requested but not injected!"),
                )
            } else {
                val currentWineProposal: WineProposalUiData? = when (config) {
                    is ShelfWineConfig -> winePartnerProvider.fetchWineProposal(
                        idCategory = config.idCategory,
                        idFamille = config.idFamille,
                    )

                    is ShopWineConfig -> winePartnerProvider.fetchWineProposal(idShop = config.shopId)
                }.mapToUi()
                wineProposalMutableState.update { currentWineProposal }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }
}

sealed interface WineProposalConfig
data class ShopWineConfig(val shopId: String) : WineProposalConfig
data class ShelfWineConfig(val idCategory: String, val idFamille: String) : WineProposalConfig
