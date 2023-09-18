package com.intermarche.moninter.ui.search.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Parcelable
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.AddToCartFrom
import com.intermarche.moninter.core.analytics.AddToCartFrom.AUTO_COMPLETE
import com.intermarche.moninter.core.analytics.GalleriesFromCalled
import com.intermarche.moninter.core.analytics.RetailMediaFromCalled
import com.intermarche.moninter.core.analytics.TagManager.SearchProductData
import com.intermarche.moninter.core.product.ProductListResult
import com.intermarche.moninter.databinding.SearchActivityBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.search.Query.Filter
import com.intermarche.moninter.domain.retailmedia.AdTrackingMetaData
import com.intermarche.moninter.domain.retailmedia.DiptyqueV2
import com.intermarche.moninter.domain.retailmedia.DisplayFormat
import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseBarCodeScannerActivity
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.addToShoppingCartList
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.ProductRegularListener
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_SEARCH
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.families.view.ProductFamiliesActivity
import com.intermarche.moninter.ui.product.productcell.CellProduct
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.recommendation.RecommendationActivity
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.ui.search.DiptyqueNoNeedForUpdate
import com.intermarche.moninter.ui.search.ProductSearchAutocompleteViewModel
import com.intermarche.moninter.ui.search.ProductSearchAutocompleteViewModel.Listener
import com.intermarche.moninter.ui.search.ProductSearchAutocompleteViewModelFactory
import com.intermarche.moninter.ui.search.SearchBarCodeScannerActivity
import com.intermarche.moninter.ui.search.SearchSuggestionCategoriesViewHolder
import com.intermarche.moninter.ui.search.SearchSuggestionPropositionsViewHolder
import com.intermarche.moninter.ui.search.SearchViewModelFactory
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.ui.shared.retailmedia.DiptyqueV2ViewModel
import com.intermarche.moninter.ui.shared.retailmedia.DiptyqueViewModel
import com.intermarche.moninter.ui.shared.retailmedia.RetailFormatViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.BannerConfig
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.ProductListViewManager
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.shared.views.product.filter.FABFiltersComponent
import com.intermarche.moninter.ui.shared.views.product.filter.FiltersFragmentListener
import com.intermarche.moninter.ui.shared.views.product.filter.showFilterFragment
import com.intermarche.moninter.ui.splash.view.SplashScreenActivity
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.ui.utils.clickhandler.handleLuckyCartClick
import com.intermarche.moninter.ui.utils.clickhandler.onGallerieSelected
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.DividerViewHolder
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.getXanderUserAgent
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.android.parcel.Parcelize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

@Suppress("LargeClass", "TooManyFunctions")
class SearchActivity :
    BaseActivity(
        R.layout.search_activity,
    ),
    ProductListViewManager.Callbacks,
    OnDialogInteractionListener,
    Listener,
    ChooseBetweenShoppingListsDialogFragmentCallback,
    FiltersFragmentListener {

    companion object {
        fun createIntent(source: Activity, query: String? = null, startScan: Boolean = false) =
            source.intentFor<SearchActivity>().apply {
                if (query != null) {
                    putExtra(ARG_QUERY, query)
                }
                if (startScan) {
                    putExtra(ARG_START_SCAN, startScan)
                }
            }

        fun createIntent(source: Activity, options: DeepLinkOptions): Intent {
            return createIntent(source).apply {
                putExtra(PARAM_SEARCH_DEEP_LINK_OPTIONS, options)
                putExtra(PARAM_SHOULD_SHOW_SCAN_BAR, false)
            }
        }

        private const val PARAM_SEARCH_DEEP_LINK_OPTIONS = "PARAM_SEARCH_DEEP_LINK_OPTIONS"
        private const val PARAM_SHOULD_SHOW_SCAN_BAR = "PARAM_SHOULD_SHOW_SCAN_BAR"

        const val ARG_IS_SEARCH_MODE = "ARG_IS_SEARCH_MODE"
        const val ARG_CURRENT_TERMS = "ARG_CURRENT_TERMS"
        const val ARG_QUERY = "arg_query"
        const val ARG_START_SCAN = "arg_start_scan"
        const val REQUEST_CODE_BARCODE_SCAN = 2019
    }

    @Parcelize
    data class DeepLinkOptions(
        val keyword: String,
        val filters: List<Int>,
        val isProductNotFound: Boolean,
    ) : Parcelable

    @Inject
    lateinit var viewModelFactory: SearchViewModelFactory

    val viewModel by lazy {
        viewModelFactory.supply()
    }

    var diptyqueViewModel: DiptyqueViewModel? = null
    var displayRetailFormat: DisplayFormat? = null
    private val retailMediaFromCalled: RetailMediaFromCalled =
        RetailMediaFromCalled.SEARCH

    @Inject
    lateinit var autocompleteViewModelFactory: ProductSearchAutocompleteViewModelFactory
    private lateinit var autocompleteViewModel: ProductSearchAutocompleteViewModel
    private val bindings by bind<SearchActivityBinding>(R.id.search_activity)

    private val disposables = CompositeDisposable()

    private val snackbars = arrayListOf<Snackbar>()
    lateinit var searchViewManager: SearchViewManager

    private var isCommingFromHome = false
    private var blockReload = false
    lateinit var eventTechnicalName: String
    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    private val defaultProductCellListener: (CellProductActions, CellProductModel) -> Unit =
        { cellProductActions, cellProductModel ->
            val listener = getProductCellListener()
            when (cellProductActions) {
                CellProductActions.PRODUCT -> {
                    listener.onShowDetails(cellProductModel.product)
                }

                CellProductActions.SHOPPING_LIST -> {
                    listener.onAddToShoppingListClick(product = cellProductModel.product)
                }

                CellProductActions.ADD_CART -> {
                    listener.onShoppingCartClick(cellProductModel, null)
                }

                CellProductActions.ADD_CART_QUANTITY -> {
                    listener.onShoppingCartQuantityClick(cellProductModel, null)
                }

                CellProductActions.ALTERNATIVES -> {
                    listener.onRecommendationClick(cellProductModel.product)
                }

                CellProductActions.DELETE -> {
                    // Nothing to Do
                }

                CellProductActions.COMMENT -> {
                    // Nothing to Do
                }
            }
        }

    @Suppress("LongMethod")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        viewModel.resetListState.observe(this) {
            searchViewManager.productListViewManager.fullScrolled = false
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        val initialQuery = intent.getStringExtra(ARG_QUERY) ?: ""

        var showScan = true
        if (intent.hasExtra(PARAM_SHOULD_SHOW_SCAN_BAR)) {
            showScan = intent.getBooleanExtra(PARAM_SHOULD_SHOW_SCAN_BAR, true)
        }
        bindings.lifecycleOwner = this

        bindings.fabFilter.setContent {
            FABFiltersComponent(state = viewModel.filtersFabState) {
                disposables.clear()
                showFilterFragment(
                    fragmentManager = supportFragmentManager,
                    filterUseCase = viewModel,
                    mode = viewModel.modeFilter,
                )
            }
        }

        bindings.searchRecyclerview.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                viewModel.onFiltersFabExpanded(dy <= 0)
            }
        })
        searchViewManager = SearchViewManager(
            rootView = rootView,
            callbacks = this,
            initalQuery = initialQuery,
            isUserConnected = viewModel.userSession.isSignedIn(),
            tagManager = tagManager,
            coroutineScope = lifecycleScope,
            luckyCartClickListener = { luckyCartAd ->
                this@SearchActivity.handleLuckyCartClick(
                    luckyCartAd,
                )
            },
            lifecycle = lifecycle,
            listener = defaultProductCellListener,
        )

        autocompleteViewModel =
            getViewModel { autocompleteViewModelFactory.supply(scope = lifecycleScope) }
        bindings.autocomplete = autocompleteViewModel
        bindings.model = viewModel
        bindings.homeGalleriesViewModel = viewModel.galleries
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.galleries.onShopSelected.collectLatest {
                    this@SearchActivity.onGallerieSelected(
                        it,
                        from = GalleriesFromCalled.RAYON,
                        tagManager,
                    )
                }
            }
        }
        disposables += viewModel.observeHomeGalleries()
            .subscribe({
                viewModel.galleries.setGalleries(it)
            }, {
            })
        viewModel.onShelvesClick.observe(
            this,
            Observer {
                goTo(ProductUniversesActivity.createIntent(this))
            },
        )

        bindings.searchLastLayout.itemAnimator = DefaultItemAnimator()

        if (showScan) {
            bindings.scan.show()
            bindings.scanDivider.show()
        } else {
            bindings.scan.go()
            bindings.scanDivider.go()
        }
        initEventTechnicalName()
        initToolbarContent()
        observeSearchEvents()
        setUpDisplayMode(savedInstanceState)
        bindings.scan.setOnClickListener {
            goTo(SearchBarCodeScannerActivity.createIntent(this), REQUEST_CODE_BARCODE_SCAN)
        }

        if (intent.hasExtra(ARG_START_SCAN)) {
            goTo(SearchBarCodeScannerActivity.createIntent(this), REQUEST_CODE_BARCODE_SCAN)
            isCommingFromHome = true
        }
        bindings.searchCompletionLayout.setContent {
            val suggestions =
                autocompleteViewModel.suggestions.collectAsStateWithLifecycle()
            val autocompleteViewModels = suggestions.value.orEmpty()
            MonInterTheme {
                AutoCompleteSuggestionSearch(
                    suggestions = autocompleteViewModels,
                    productCellListener = defaultProductCellListener,
                    hideKeyBoard = {
                        this.hideKeyBoard()
                    },
                )
            }
        }
        autocompleteViewModel.onClickLastQueryBehaviorSubject.observe(
            this,
            Observer {
                if (it.isNotBlank()) {
                    bindings.searchLastLayout.go(true)
                    bindings.scan.go(true)
                    bindings.scanDivider.go(true)
                    tagContext.updateSearchKeyword(it)
                    setResultsMode(it)
                }
            },
        )
        viewModel.luckyCartAd.observe(this) { luckyCartAd ->
            luckyCartAd?.let {
                searchViewManager.productListViewManager.setLuckyCartBanner(
                    it,
                    BannerConfig.LUCKY_CART_BANNER_SEARCH_POSITION,
                    30,
                )
            }
        }
        addSuggestionTagHandler()
    }

    private fun initToolbarContent() {
        bindings.toolbarComposeContent.setContent {
            MonInterTheme {
                val searchState = searchViewManager.searchUiState.collectAsStateWithLifecycle()
                val cartState = viewModel.cartSummaryUiState.collectAsStateWithLifecycle()
                SearchInteractiveTopAppBar(
                    modifier = Modifier.fillMaxWidth(),
                    searchState = searchState.value,
                    cartSummaryUiState = cartState.value,
                    onQuerySubmit = { text ->
                        searchViewManager.setQuery(text)
                    },
                    onQueryTextChange = { text ->
                        searchViewManager.onQueryTextChanged(inputText = text)
                    },
                    onOpenSearchInput = { searchViewManager.setSearchMode() },
                    onCartClickListener = {
                        goTo(ShoppingCartActivity.createIntent(this@SearchActivity))
                    },
                )
            }
        }
    }

    private fun observeSearchEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(state = Lifecycle.State.RESUMED) {
                searchViewManager.searchActionFlow.onEach {
                    when (it) {
                        is SearchInputChangeEvent -> {
                            val text = it.text
                            autocompleteViewModel.terms = text
                            if (text.isNotEmpty()) {
                                bindings.scan.go(true)
                                bindings.searchLastLayout.go(true)
                                bindings.scanDivider.go(true)
                            } else {
                                bindings.scan.show(true)
                                bindings.searchLastLayout.show(false)
                                bindings.scanDivider.show(true)
                            }
                        }

                        is SubmitSearchEvent -> {
                            val text = it.query
                            searchViewManager.productListViewManager.fullScrolled = false
                            tagContext.updateSearchKeyword(text)
                            tagContext.updateListName(text)
                            if (::eventTechnicalName.isInitialized) {
                                tagManager.tagEvent(eventTechnicalName, eventLabel = text)
                            }
                            initEventTechnicalName()
                            autocompleteViewModel.saveLastQuery(text)
                            setResultsMode(text)
                            viewModel.hideProductNotFoundMessage()
                        }
                    }
                }.launchIn(lifecycleScope)
            }
        }
    }

    private fun addSuggestionTagHandler() {
        lifecycleScope.launch(Dispatchers.IO) {
            lifecycle.repeatOnLifecycle(state = Lifecycle.State.RESUMED) {
                autocompleteViewModel.getSuggestionProductFlow().flowOn(Dispatchers.IO).collect {
                    tagManager.tagEcommerceAutoCompleteProductImpression(
                        products = it,
                        shoppingCart = viewModelFactory.shoppingCart,
                    )
                }
            }
        }
    }

    private fun getProductCellListener(): ProductRegularListener {
        return object : ProductRegularListener {
            override fun onShoppingCartClick(
                model: CellProductModel,
                adTrackingMetaData: AdTrackingMetaData?,
            ) {
                addToShoppingCart(
                    model.product,
                    tagManager = tagManager,
                    action = { quantity ->
                        viewModel.updateItemQuantity(model.product, quantity)
                    },
                    isLimitationExceeded = viewModel.isProductAdditionLimitExceededForProducts(
                        model.product,
                    ),
                    from = AUTO_COMPLETE,
                    searchProductData = SearchProductData(
                        autocompleteViewModel.getCurrentKeyword(),
                        autocompleteViewModel.getProductPosition(model.product),
                    ),
                    adTrackingMetaData = adTrackingMetaData,
                )
            }

            override fun onShoppingCartQuantityClick(
                model: CellProductModel,
                adTrackingMetaData: AdTrackingMetaData?,
            ) {
                QuantityPickerDialog.show(
                    activity = this@SearchActivity,
                    product = model.product,
                    quantityIncrementCount = viewModel.getShoppingCartItemQuantity(model.product),
                    offerId = null,
                    adTrackingMetaData = adTrackingMetaData,
                )
            }

            override fun onAddToShoppingListClick(product: Product) {
                addToShoppingCartList(product = product)
            }

            override fun onRecommendationClick(product: Product) {
                goTo(
                    RecommendationActivity.createIntent(
                        this@SearchActivity,
                        product,
                        screenName = RecommendationScreenTag.AUTOCOMPLET,
                    ),
                )
            }

            override fun onShowDetails(
                product: Product,
            ) {
                tagManager.tagEvent(
                    getString(R.string.interaction_search_product_product_item),
                    product.idProduit,
                )

                tagManager.sendSelectedProductSearchAutoCompleteECom(
                    product = product,
                    searchProductData = SearchProductData(
                        autocompleteViewModel.getCurrentKeyword(),
                        autocompleteViewModel.getProductPosition(product),
                    ),
                )

                startActivity(
                    ProductDetailsActivity.createIntent(
                        this@SearchActivity,
                        product,
                        FROM_SEARCH,
                    ),
                )
            }
        }
    }

    private fun setUpDisplayMode(savedInstanceState: Bundle?) {
        if (savedInstanceState != null && !savedInstanceState.getBoolean(
                ARG_IS_SEARCH_MODE,
                true,
            )
        ) {
            val searchTerms = savedInstanceState.getString(ARG_CURRENT_TERMS) ?: ""
            searchViewManager.updateSearchState(false, searchTerms)
            setResultsMode(searchTerms)
        } else {
            val options =
                intent.extras?.getParcelable<DeepLinkOptions>(PARAM_SEARCH_DEEP_LINK_OPTIONS)
            options?.let { setDeepLinkedMode(it) } ?: searchViewManager.setSearchMode()
        }
    }

    private fun initEventTechnicalName() {
        eventTechnicalName = getString(R.string.interaction_search_product_classic)
    }

    private fun setDeepLinkedMode(options: DeepLinkOptions) {
        disposables += viewModel.observeEcommerceAvailability()
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ available -> setupContentFromEcommerceState(options, available) }, {
                Timber.e(it)
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.observeEcommerceAvailability()",
                )
            })
    }

    private fun setupContentFromEcommerceState(options: DeepLinkOptions, isEcommerce: Boolean) {
        if (!isEcommerce) {
            searchViewManager.setNotEcommerce()
            return
        }
        if (options.filters.isEmpty()) {
            setResultsMode(
                currentTerms = options.keyword,
                showErrorMessage = options.isProductNotFound,
            )
        } else {
            disposables += viewModel.observeFiltersForQuery(options.keyword, options.filters)
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                    { filters ->
                        setResultsMode(options.keyword, filters)
                    },
                    { startActivity(intentFor<SplashScreenActivity>()) },
                )
        }
    }

    private fun setupProductListDisposables() {
        if (!blockReload) {
            disposables += viewModel.productList
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ state ->
                    snackbars.forEach { it.dismiss() }
                    when {
                        state.success -> state.asSuccess().data.let { productList ->
                            if (productList.lastPageIndex == productList.totPageCount) {
                                searchViewManager.productListViewManager.fullScrolled = true
                            }
                            productList.redirectionShop?.let {
                                goTo(ShopActivity.createIntent(this, shopId = it.shopId))
                                finish()
                            } ?: kotlin.run {
                                tagContext.updateSearchResult(
                                    totalPageNumber = productList.totPageCount,
                                    totalResult = productList.totalProductCount,
                                )
                                val selectedFilters =
                                    viewModel.getCurrentSelectedFilters()
                                tagFilters(selectedFilters)
                                val shouldResetRecyclerViewPosition =
                                    viewModel.shouldResetRecyclerPosition
                                viewModel.shouldResetRecyclerPosition = false
                                searchViewManager.setData(
                                    selectedFilters = selectedFilters,
                                    items = productList.products,
                                    containsAlcoholBanner = productList.containsAlcohol,
                                    shouldResetRecyclerViewPosition = shouldResetRecyclerViewPosition,
                                    forceUpdate = viewModel.forceUpdate,
                                )
                                tagManager.tagScreenView(screenName)
                                manageRetailMedia(selectedFilters)
                            }
                        }

                        state.error -> {
                            tagContext.updateSearchResult(0, 0)
                            tagManager.tagScreenView(screenName)
                            handleError(state.asError())
                        }

                        state.loading -> searchViewManager.onLoading()
                    }
                }, {
                    Timber.e(it)
                    CrashlyticsExceptionReporter.reportNotFatalException(
                        it,
                        "${this::class.java.simpleName}.viewModel.searchResults()",
                    )
                })
        } else {
            blockReload = false
        }
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.observeNetworkInfo()
            .filter { !it.isConnected }
            .subscribe({
                snackbars += displaySnackbar(
                    view = rootView,
                    messageRes = R.string.search_snackbar_no_network,
                    actionLabelRes = R.string.search_snackbar_cta_ok,
                    duration = Snackbar.LENGTH_INDEFINITE,
                    action = { snackbar ->
                        snackbar.dismiss()
                    },
                )
            }, {
                Timber.e(it)
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.observeNetworkInfo()",
                )
            })
        setupProductListDisposables()

        autocompleteViewModel.listener = this

        tagContext.updatePageSort(viewModel.currentSort)
        if (searchViewManager.searchUiState.value.isSearchMode) {
            tagManager.tagSearchAutoCompleteOverLay()
        } else {
            tagManager.tagScreenView(screenName)
        }
    }

    private fun handleError(error: State.Error<ProductListResult>) {
        when (error.throwable) {
            is NotECommerceStoreException -> {
                searchViewManager.setNotEcommerce()
            }

            else -> {
                searchViewManager.onError(getString(error.throwable.toCommonErrorStringRes()))
            }
        }
    }

    private val retailMediaProductListener: ProductRegularListener by lazy {
        object :
            ProductRegularListener {
            override fun onShoppingCartClick(
                model: CellProductModel,
                adTrackingMetaData: AdTrackingMetaData?,
            ) {
                (this@SearchActivity).onShoppingCartClick(model, adTrackingMetaData)
            }

            override fun onShoppingCartQuantityClick(
                model: CellProductModel,
                adTrackingMetaData: AdTrackingMetaData?,
            ) {
                this@SearchActivity.onShoppingCartQuantityClick(
                    model,
                    adTrackingMetaData,
                )
            }

            override fun onAddToShoppingListClick(
                product: Product,
            ) {
                this@SearchActivity.onAddToFavouriteListClick(product)
            }

            override fun onRecommendationClick(product: Product) {
                // nothing to do.
            }

            override fun onShowDetails(
                product: Product,
            ) {
                this@SearchActivity.onShowDetails(
                    product = product,
                )
            }
        }
    }

    @Suppress("LongMethod")
    private fun manageRetailMedia(selectedFilters: List<Filter>) {
        val userAgent = this.getXanderUserAgent()
        disposables += viewModel.fetchRetailMediaFormat(selectedFilters, userAgent)
            .subscribe(
                { retailFormat ->
                    when (retailFormat) {
                        is DisplayFormat -> {
                            if (displayRetailFormat?.retailMediaAd != retailFormat.retailMediaAd) {
                                searchViewManager.productListViewManager.setDisplay(
                                    retailFormat,
                                )
                                tagManager.sendRetailMediaImpression(
                                    retailFormat.retailMediaAd,
                                    from = retailMediaFromCalled,
                                )
                            }
                            displayRetailFormat = retailFormat
                        }

                        is DiptyqueV2 -> {
                            (diptyqueViewModel as? RetailFormatViewModel)?.dispose()
                            diptyqueViewModel = DiptyqueV2ViewModel(
                                shoppingCart = viewModel.shoppingCart,
                                androidResources = AndroidResources(this),
                                onlinePreferences = onlinePreferences,
                                diptyqueV2 = retailFormat,
                                productListener = retailMediaProductListener,
                                tagManager = tagManager,
                            ).also {
                                searchViewManager.productListViewManager.setDiptyque(it)
                                tagManager.sendRetailMediaImpression(
                                    retailFormat.retailMediaAd,
                                    from = retailMediaFromCalled,
                                )
                            }
                        }

                        else -> {
                            // Nothing to Do
                        }
                    }
                },
                {
                    if (it !is DiptyqueNoNeedForUpdate) {
                        searchViewManager.productListViewManager.setDiptyque(null)
                    }
                },
            )
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_BARCODE_SCAN) {
            when (resultCode) {
                SearchBarCodeScannerActivity.RESULT_PRODUCT_NOT_FOUND -> {
                    val barCodeText =
                        data?.extras?.getString(BaseBarCodeScannerActivity.EXTRA_BARCODE, "")
                            ?: ""
                    showBarCodeEmptyState(barCodeText)
                    blockReload = true
                }

                Activity.RESULT_CANCELED -> {
                    if (isCommingFromHome) {
                        finish()
                    }
                }
            }
        }
    }

    private fun showBarCodeEmptyState(barCodeText: String) {
        bindings.scan.go(true)
        bindings.searchLastLayout.go(true)
        bindings.scanDivider.go(true)
        searchViewManager.showEmptyStateScan(barCodeText)
        viewModel.emptyResultText.set(
            resources.getString(
                R.string.search_zero_results,
                barCodeText,
            ),
        )
    }

    private fun tagFilters(selectedFilters: List<Filter>) {
        val usedFilters = selectedFilters.toSet()
        tagManager.sendFilterTypesUsage(usedFilters)
    }

    override fun onPause() {
        disposables.clear()
        dialog?.dismiss()
        dialog = null
        hideKeyBoard()
        autocompleteViewModel.listener = null
        if (isFinishing) {
            searchViewManager.productListViewManager.clearTimersFlashSale()
        }
        super.onPause()
    }

    override fun onStop() {
        if (isTagContextInitialized()) {
            tagContext.updateSearchKeyword(null)
            tagContext.updateSearchResult(null, null)
            tagContext.updatePageFilter(null)
            tagContext.updatePageSort(null)
        }
        super.onStop()
    }

    override fun onDestroy() {
        (diptyqueViewModel as? RetailFormatViewModel)?.dispose()
        displayRetailFormat = null
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        searchViewManager.onSaveInstanceState(outState)
        val state = searchViewManager.searchUiState.value
        outState.putBoolean(ARG_IS_SEARCH_MODE, state.isSearchMode)
        outState.putString(ARG_CURRENT_TERMS, state.searchTerms)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        searchViewManager.onRestoreInstanceState(savedInstanceState)
    }

    override fun onBackPressed() {
        if (isCommingFromHome) {
            finish()
        }
        if (bindings.scan.visibility == View.VISIBLE) {
            bindings.scan.go()
            bindings.scanDivider.go()
            bindings.searchLastLayout.go()
        }
        if (searchViewManager.shouldDisplayResultMode) {
            setResultsMode(
                searchViewManager.searchUiState.value.searchTerms,
                forceReload = false,
            )
        } else {
            super.onBackPressed()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    /* *********************************************
     * Autocomplete listeners
     * *********************************************/
    override fun onSuggestionChosen(suggestion: String) {
        eventTechnicalName = getString(R.string.interaction_search_product_completion)
        tagContext.updateSearchKeyword(suggestion)
        // here add a query State!
        searchViewManager.setQuery(suggestion)
    }

    override fun onPathChosen(path: List<ProductCategory>) {
        when (path.size) {
            // this is a universe
            1 -> {
                ProductShelvesActivity.createIntent(this, path[0])
            }
            // this is a shelf in the universe
            2 -> {
                ProductFamiliesActivity.createIntent(this, path[1], path[0])
            }
            // this is a family from a shelf
            3 -> {
                ProductFamiliesActivity.createIntent(this, path[1], path[0], path[2].id)
            }

            else -> null
        }?.let {
            tagManager.tagEvent(
                getString(R.string.interaction_search_product_shelf_item),
                path.last().name,
            )
            goTo(it)

            finish()
        }
    }

    /* *********************************************
     * Results mode
     * *********************************************/

    private fun setResultsMode(
        currentTerms: String,
        filters: List<Filter> = emptyList(),
        forceReload: Boolean = true,
        showErrorMessage: Boolean = false,
    ) {
        if (searchViewManager.shouldRunSearch(currentTerms, forceReload)) {
            searchViewManager.clearContent()
            viewModel.setSearchQuery(currentTerms, filters)
        }

        hideKeyBoard()
        searchViewManager.updateResultMode(currentTerms)
        bindings.searchLastLayout.go()
        if (showErrorMessage) {
            viewModel.generateFullStoreName()
        }
        viewModel.fullStoreNameFlow.onEach {
            searchViewManager.productListViewManager.setProductNotFound(it)
        }.launchIn(lifecycleScope)

        viewModel.emptyResultText.set(
            resources.getString(
                R.string.search_zero_results,
                currentTerms,
            ),
        )
    }

    /* ***************** */
    /*  Quantity Picker  */
    /* ***************** */

    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?,
        adTrackingMetaData: AdTrackingMetaData?,
        from: AddToCartFrom?,
    ) {
        viewModel.updateItemQuantity(
            product,
            newQuantity,
            oldQuantity,
            offerId = product.marketPlace?.offerId,
        )
        tagManager.tagAddToCart(
            product = product,
            newQuantity = newQuantity,
            oldQuantity = oldQuantity,
            from = AUTO_COMPLETE,
            searchProductData = SearchProductData(
                autocompleteViewModel.getCurrentKeyword(),
                autocompleteViewModel.getProductPosition(product),
            ),
            adTrackingMetaData = adTrackingMetaData,
        )
    }

    private fun showQuantityPicker(product: Product, adTrackingMetaData: AdTrackingMetaData?) {
        product.marketPlace?.let {
            val offerId = it.offerId
            if (offerId != null) {
                QuantityPickerDialog.show(
                    this,
                    product = product,
                    quantityIncrementCount = viewModel.getMKPCartItem(
                        idPdrouct = product.getIdProduct(offerId),
                        offerId = offerId,
                    )?.quantityIncrementCount,
                    offerId = it.offerId,
                    adTrackingMetaData = adTrackingMetaData,
                )
            }
        } ?: kotlin.run {
            QuantityPickerDialog.show(
                activity = this,
                product = product,
                quantityIncrementCount = viewModel.getShoppingCartItemQuantity(product),
                offerId = null,
                adTrackingMetaData = adTrackingMetaData,
            )
        }
    }

    private fun updateMarketPlacePriceLocal(product: Product) {
        val marketPlacePrice = product.marketPlace?.offers?.firstOrNull()?.price
        if (marketPlacePrice != null) {
            product.pricePerUnit = marketPlacePrice
        }
    }

    /* ***************** */
    /*    View Manager   */
    /* ***************** */
    override fun onFlashSaleFinished(productId: String) {
        viewModel.removeFlashSaleFromShoppingCart(productId)
    }

    fun onRecommendationClick(product: Product) {
        goTo(
            RecommendationActivity.createIntent(
                this@SearchActivity,
                product,
                screenName = RecommendationScreenTag.SEARCH,
            ),
        )
    }

    fun onShoppingCartClick(model: CellProductModel, adTrackingMetaData: AdTrackingMetaData?) {
        updateMarketPlacePriceLocal(model.product)
        dialog = addToShoppingCart(
            model.product,
            tagManager = tagManager,
            action = { quantity ->
                viewModel.updateItemQuantity(
                    model.product,
                    quantity,
                    offerId = model.product.marketPlace?.offerId,
                )
            },
            isLimitationExceeded = viewModel.isProductAdditionLimitExceededForProducts(
                model.product,
            ),
            from = AUTO_COMPLETE,
            searchProductData = SearchProductData(
                autocompleteViewModel.getCurrentKeyword(),
                autocompleteViewModel.getProductPosition(model.product),
            ),
            adTrackingMetaData = adTrackingMetaData,
        )
    }

    fun onShoppingCartQuantityClick(
        model: CellProductModel,
        adTrackingMetaData: AdTrackingMetaData?,
    ) {
        showQuantityPicker(model.product, adTrackingMetaData)
    }

    override fun onNextPageRequested() {
        viewModel.nextPage()
    }

    override fun onRetryRequested() {
        viewModel.retry()
    }

    override fun onFilterDelete(filter: Filter) {
        viewModel.removeFilter(filter)
    }

    fun onShowDetails(
        product: Product,
    ) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                tagManager.sendProductClickECom(
                    product,
                    viewModel.getShoppingCartItemQuantity(product, product.marketPlace?.offerId),
                )
            }
            startActivity(
                ProductDetailsActivity.createIntent(
                    this@SearchActivity,
                    product,
                    FROM_SEARCH,
                ),
            )
        }
    }

    fun onAddToFavouriteListClick(product: Product) {
        addToShoppingCartList(product)
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem)
    }

    override fun sendScreenTag() {
        // Send Tag Manually
    }

    override fun onDismiss() {
        setupProductListDisposables()
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AutoCompleteSuggestionSearch(
    suggestions: List<AutobindedViewModel>,
    productCellListener: (CellProductActions, CellProductModel) -> Unit,
    hideKeyBoard: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .pointerInteropFilter(onTouchEvent = {
                hideKeyBoard()
                false
            }),
    ) {
        items(suggestions) {
            when (it) {
                is ProductItemViewModel -> {
                    CellProduct(
                        cellModel = it.cellModel,
                        shoppingListAllowed = it.isAddToShoppingListVisible.value,
                        listener = productCellListener,
                    )
                }

                is SearchSuggestionPropositionsViewHolder -> {
                    SearchSuggestionPropositionsComposable(it)
                }

                is SearchSuggestionCategoriesViewHolder -> {
                    SearchSuggestionCategoriesCompose(it)
                }

                is DividerViewHolder -> {
                    ItmDivider(modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
fun SearchSuggestionPropositionsComposable(state: SearchSuggestionPropositionsViewHolder) {
    TextContentMR(
        modifier = Modifier
            .fillMaxWidth()
            .background(ItmColors.white)
            .clickable {
                state.onSuggestionSelected()
            }
            .padding(16.dp),
        labelString = state.suggestion,
    )
}

@Composable
fun SearchSuggestionCategoriesCompose(state: SearchSuggestionCategoriesViewHolder) {
    TextContentMR(
        modifier = Modifier
            .fillMaxWidth()
            .background(ItmColors.white)
            .clickable { state.onSuggestionSelected() }
            .padding(16.dp),
        labelAnnotatedString = buildAnnotatedString {
            val separator = LocalContext.current.getString(R.string.suggestion_shelves_separator)
            val categories = state.family.name.split(">")
            categories.forEachIndexed { index, category ->
                if (index > 0) {
                    append(separator)
                }

                val isLastCategory = index == categories.size - 1
                val style = if (isLastCategory) {
                    SpanStyle(fontWeight = FontWeight.Bold)
                } else {
                    SpanStyle()
                }

                withStyle(style) {
                    append(category)
                }
            }
        },
    )
}
