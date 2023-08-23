package com.intermarche.moninter.ui.search

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.core.product.addPage
import com.intermarche.moninter.domain.BuildConfig
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.NetworkInfo
import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.domain.cart.CartsStateUseCase
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Sort
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.retailmedia.RetailMediaAdFormat
import com.intermarche.moninter.domain.retailmedia.RetailMediaRequest
import com.intermarche.moninter.domain.retailmedia.RetailMediaUseCase
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.domain.store.shop.GetHomeGalleriesInteractor
import com.intermarche.moninter.domain.store.shop.GetShopUseCase
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.designsystem.organisms.topappbar.CartSummaryUiState
import com.intermarche.moninter.ui.home.view.HomeGalleryViewModel
import com.intermarche.moninter.ui.productList.BaseViewModelProductList
import com.intermarche.moninter.ui.productList.QueryParamsSearch
import com.intermarche.moninter.ui.shared.logic.observeSearchTextAvailability
import com.intermarche.moninter.ui.shared.views.product.BannerConfig
import com.intermarche.moninter.ui.shared.views.product.ProductNotFoundViewModel
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import com.intermarche.moninter.ui.shared.views.product.filter.Mode.Search
import com.intermarche.moninter.ui.toUiModel
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.schedulers.Schedulers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import timber.log.Timber
import java.util.Locale
import kotlin.math.max
import kotlin.properties.Delegates

@Suppress("LongParameterList")
class SearchViewModelFactory(
    private val networkInfoStream: NetworkInfoStream,
    private val productSearchRepository: ProductSearchRepository,
    val shoppingCart: ShoppingCart,
    private val storesManager: UserStoresManager,
    private val locale: Locale,
    private val resources: AndroidResources,
    private val exceptionReporter: ExceptionReporter,
    private val userSession: UserSession,
    private val tagContext: TagContext,
    private val getHomeGalleriesInteractor: GetHomeGalleriesInteractor,
    private val luckyCartUseCase: LuckyCartUseCase,
    private val retailMediaUseCase: RetailMediaUseCase,
    private val localPreferences: LocalPreferences,
    private val onlinePreferences: OnlinePreferences,
    private val tagManager: TagManager,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val cartsStateUseCase: CartsStateUseCase,
    private val getShopUseCase: GetShopUseCase,
    private val consentManager: ConsentManager,
) {
    fun supply(): SearchViewModel {
        return SearchViewModel(
            networkInfoStream,
            productSearchRepository,
            shoppingCart,
            storesManager,
            locale,
            resources,
            exceptionReporter,
            userSession,
            tagContext,
            getHomeGalleriesInteractor,
            modeFilter = Search,
            luckyCartUseCase = luckyCartUseCase,
            retailMediaUseCase = retailMediaUseCase,
            localPreferences = localPreferences,
            onlinePreferences = onlinePreferences,
            tagManager = tagManager,
            quantityUpdateUseCase = quantityUpdateUseCase,
            cartsStateUseCase = cartsStateUseCase,
            getShopUseCase = getShopUseCase,
            consentManager = consentManager,
        )
    }
}

@Suppress("LongParameterList")
class SearchViewModel(
    private val networkInfoStream: NetworkInfoStream,
    private val productSearchRepository: ProductSearchRepository,
    shoppingCart: ShoppingCart,
    private val storesManager: UserStoresManager,
    locale: Locale,
    val resources: AndroidResources,
    private val exceptionReporter: ExceptionReporter,
    userSession: UserSession,
    tagContext: TagContext,
    private val getHomeGalleriesInteractor: GetHomeGalleriesInteractor,
    modeFilter: Mode,
    luckyCartUseCase: LuckyCartUseCase,
    private val retailMediaUseCase: RetailMediaUseCase,
    localPreferences: LocalPreferences,
    val onlinePreferences: OnlinePreferences,
    val tagManager: TagManager,
    quantityUpdateUseCase: QuantityUpdateUseCase,
    cartsStateUseCase: CartsStateUseCase,
    getShopUseCase: GetShopUseCase,
    consentManager: ConsentManager,
) : BaseViewModelProductList(
    productListRepository = productSearchRepository,
    shoppingCart = shoppingCart,
    storesManager = storesManager,
    tagContext = tagContext,
    resources = resources,
    luckyCartUseCase = luckyCartUseCase,
    exceptionReporter = exceptionReporter,
    userSession = userSession,
    locale = locale,
    initialFilterMode = modeFilter,
    localPreferences = localPreferences,
    tagManager = tagManager,
    quantityUpdateUseCase = quantityUpdateUseCase,
    getShopUseCase = getShopUseCase,
    consentManager = consentManager,
) {

    private val luckyCartDisposable: CompositeDisposable = CompositeDisposable()
    private val _luckyCartAd: MutableLiveData<LuckyCartAd?> = MutableLiveData()
    val luckyCartAd: LiveData<LuckyCartAd?> = _luckyCartAd
    private var lucyCartCategorySearchId by Delegates.observable("") { _, _, newValue ->
        if (FeatureFlippingConfig.isLuckyCartSearchEnabled() && newValue.isNotBlank()) {
            luckyCartDisposable.clear()
            luckyCartDisposable += loadLuckyCartBanner(newValue)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                    _luckyCartAd.value = it
                }, {
                    Timber.e(it)
                    _luckyCartAd.value = null
                })
        }
    }

    private val _cartSummaryState = MutableStateFlow(CartSummaryUiState())
    val cartSummaryUiState: StateFlow<CartSummaryUiState> = _cartSummaryState

    var currentSearchKeyWord = ""
    var lastRetailMediaSearchKeyWordSent = ""
    var lastRetailMediaFilterSent: String? = null

    val galleries by lazy {
        HomeGalleryViewModel()
    }

    val emptyResultText = ObservableString("")

    var onShelvesClick = MutableLiveData<Unit>()

    private val _fullStoreNameFlow = MutableStateFlow<ProductNotFoundViewModel?>(null)
    val fullStoreNameFlow: StateFlow<ProductNotFoundViewModel?> = _fullStoreNameFlow.asStateFlow()
    private val fullStoreNameDisposable: CompositeDisposable = CompositeDisposable()
    fun generateFullStoreName() {
        storesManager.getStoreOrError()
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({ store ->
                _fullStoreNameFlow.update {
                    ProductNotFoundViewModel(store.fullStoreName)
                }
            }, { error ->
                Timber.e(error)
            })
            .addTo(fullStoreNameDisposable)
    }

    fun hideProductNotFoundMessage() {
        _fullStoreNameFlow.update {
            null
        }
    }
    init {
        cartsStateUseCase.cartsState.map { it.toUiModel() }.onEach { model ->
            _cartSummaryState.update { model }
        }.launchIn(viewModelScope)
    }

    override fun onProductListUpdated(productList: ProductList): ProductList {
        productList.luckyCartSearchCategoryId?.let {
            lucyCartCategorySearchId = it
        }
        return lastProductList.addPage(productList, exceptionReporter)
    }

    fun goToShelves() {
        onShelvesClick.value = Unit
    }

    fun observeNetworkInfo(): Single<NetworkInfo> =
        networkInfoStream.observeNetworkInfo().firstOrError()

    fun setSearchQuery(
        query: String,
        filters: List<Query.Filter>,
    ) {
        if (query != currentSearchKeyWord) {
            this.filters = emptyList()
            this.currentSort = Sort.DEFAULT
            this.userSelectedFilters.clear()
        }
        queryParams.accept(
            QueryParamsSearch(
                page = 1,
                searchText = query,
                filters = filters,
                totalPages = max(lastProductList.totalPageCount, 1),
            ),
        )
        currentSearchKeyWord = query
    }

    fun fetchRetailMediaFormat(
        selectedFilters: List<Query.Filter>,
        userAgent: String?,
    ): Observable<RetailMediaAdFormat> {
        val shouldCheckForUpdate = if (lastRetailMediaSearchKeyWordSent.isEmpty()) {
            true
        } else {
            !(
                lastRetailMediaSearchKeyWordSent == currentSearchKeyWord &&
                    lastRetailMediaFilterSent == selectedFilters.firstOrNull()?.id
                )
        }
        lastRetailMediaSearchKeyWordSent = currentSearchKeyWord
        lastRetailMediaFilterSent = selectedFilters.firstOrNull()?.id
        val diptyqueRequest = RetailMediaRequest(
            searchKeyword = lastRetailMediaSearchKeyWordSent,
            filterId = lastRetailMediaFilterSent,
            userAgent = userAgent,
            placementID = if (BuildConfig.DEBUG) {
                BannerConfig.SEARCH_PLACEMENT_ID_DEBUG
            } else {
                BannerConfig.SEARCH_PLACEMENT_ID_RELEASE
            },
        )
        val displayRequest =
            diptyqueRequest.copy(
                placementID = if (BuildConfig.DEBUG) {
                    BannerConfig.DISPLAY_PLACEMENT_ID_DEBUG
                } else {
                    BannerConfig.DISPLAY_PLACEMENT_ID_RELEASE
                },
            )
        return if (shouldCheckForUpdate) {
            retailMediaUseCase.fetchAds(
                if (FeatureFlippingConfig.isDisplayHelenaEnabled()) {
                    listOf(
                        diptyqueRequest,
                        displayRequest,
                    )
                } else {
                    listOf(diptyqueRequest)
                },
            )
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
        } else {
            Observable.error(DiptyqueNoNeedForUpdate())
        }
    }

    fun observeFiltersForQuery(query: String, filters: List<Int>): Single<List<Query.Filter>> {
        return storesManager.getStoreOrError()
            .flatMap {
                productSearchRepository.getProductByQuery(it.id, Query(query))
            }
            .subscribeOn(ItmSchedulers.io())
            .map { it.filters.filter { filter -> filters.contains(filter.id.toIntOrNull()) } }
    }

    fun getMKPCartItem(idPdrouct: String, offerId: String): ShoppingCart.Item? =
        shoppingCart[idPdrouct, offerId]

    fun observeEcommerceAvailability() = observeSearchTextAvailability(storesManager)
    override fun onCleared() {
        luckyCartDisposable.clear()
        super.onCleared()
    }

    fun observeHomeGalleries(): Observable<List<HomeShop>> {
        return getHomeGalleriesInteractor.execute()
            .map {
                (it.homeGallery?.shops) ?: emptyList()
            }.subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
    }
}

class DiptyqueNoNeedForUpdate : Throwable("No need for update in Diptyque")
