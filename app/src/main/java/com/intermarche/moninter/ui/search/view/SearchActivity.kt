package com.intermarche.moninter.ui.search.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Parcelable
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView.OnQueryTextListener
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.RecyclerView
import com.criteo.storetailsdk.view.StoFormatOptionType
import com.criteo.storetailsdk.view.managing.StoPageType.StoSearchPage
import com.criteo.storetailsdk.view.models.StoFormat
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagError
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.analytics.TagManager.ADD_TO_CART_FROM.AUTO_COMPLETE
import com.intermarche.moninter.analytics.TagManager.SearchProductData
import com.intermarche.moninter.core.product.ProductListResult
import com.intermarche.moninter.databinding.SearchActivityBinding
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.search.Query.Filter
import com.intermarche.moninter.domain.retailmedia.DisplayFormat
import com.intermarche.moninter.domain.retailmedia.Dyptique
import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseBarCodeScannerActivity
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.addToShoppingCartList
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.criteo.ButterflyViewModel
import com.intermarche.moninter.ui.criteo.StoFormatViewModelFactory
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.ProductRegularListener
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.galleries.GalleriesActivity
import com.intermarche.moninter.ui.home.view.HomeGalleryViewModel
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_FAVOURITE
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_SEARCH
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.families.view.ProductFamiliesActivity
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.recommendation.RecommendationActivity
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.ui.search.DyptiqueNoNeedForUpdate
import com.intermarche.moninter.ui.search.ProductSearchAutocompleteViewModel
import com.intermarche.moninter.ui.search.ProductSearchAutocompleteViewModel.Listener
import com.intermarche.moninter.ui.search.ProductSearchAutocompleteViewModelFactory
import com.intermarche.moninter.ui.search.SearchBarCodeScannerActivity
import com.intermarche.moninter.ui.search.SearchViewModelFactory
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.BannerConfig
import com.intermarche.moninter.ui.shared.views.product.ButterFlyModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.DyptiqueViewModel
import com.intermarche.moninter.ui.shared.views.product.ProductListAdapter
import com.intermarche.moninter.ui.shared.views.product.ProductListViewManager
import com.intermarche.moninter.ui.shared.views.product.RetailFormatInteractionListener
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.shared.views.product.filter.FABFiltersComponent
import com.intermarche.moninter.ui.shared.views.product.filter.FiltersFragment
import com.intermarche.moninter.ui.splash.view.SplashScreenActivity
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.ui.utils.clickhandler.handleLuckyCartClick
import com.intermarche.moninter.ui.utils.clickhandler.handleShopRedirection
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.getXanderUserAgent
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.inputMethodManager
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.openRedirectCriteo
import com.intermarche.moninter.utils.safeGet
import com.intermarche.moninter.utils.show
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject
import kotlinx.android.parcel.Parcelize
import kotlinx.android.synthetic.main.search_activity.*
import timber.log.Timber

@Suppress("LargeClass")
class SearchActivity :
    NavigableActivity(
        R.layout.search_activity, Type.SHELVES,
        useNavigableCoordinatorLayout = false
    ),
    ProductListViewManager.Callbacks,
    OnDialogInteractionListener,
    Listener,
    ChooseBetweenShoppingListsDialogFragmentCallback,
    HomeGalleryViewModel.Listener {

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
    data class DeepLinkOptions(val keyword: String, val filters: List<Int>) : Parcelable

    @Inject
    lateinit var viewModelFactory: SearchViewModelFactory

    val viewModel by lazy {
        viewModelFactory.supply()
    }

    var dyptiqueViewModel: DyptiqueViewModel? = null
    var displayRetailFormat: DisplayFormat? = null
    val retailMediaFromCalled: TagManager.RetailMediaFromCalled =
        TagManager.RetailMediaFromCalled.SEARCH

    @Inject
    lateinit var autocompleteViewModelFactory: ProductSearchAutocompleteViewModelFactory
    private lateinit var autocompleteViewModel: ProductSearchAutocompleteViewModel
    private val bindings by bind<SearchActivityBinding>(R.id.search_activity)

    private val disposables = CompositeDisposable()

    private val snackbars = arrayListOf<Snackbar>()
    lateinit var searchViewManager: SearchViewManager

    private var isCommingFromHome = false
    private var blockReload = false

    @Inject
    lateinit var stoFormatViewModelFactory: StoFormatViewModelFactory
    lateinit var butterFlyViewModel: ButterflyViewModel
    lateinit var eventTechnicalName: String
    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    @ExperimentalAnimationApi
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        butterFlyViewModel = getViewModel {
            stoFormatViewModelFactory.supply(tagManager)
        }.butterflyViewModel
        lifecycle.addObserver(butterFlyViewModel)
        butterFlyViewModel.stoFormat.observe(
            this,
            Observer<ButterFlyModel?> {
                searchViewManager.productListViewManager.addCriteoButterFly(it)
            }
        )
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        var initialQuery = intent.getStringExtra(ARG_QUERY) ?: ""

        var showScan = true
        if (intent.hasExtra(PARAM_SHOULD_SHOW_SCAN_BAR)) {
            showScan = intent.getBooleanExtra(PARAM_SHOULD_SHOW_SCAN_BAR, true)
        }

        bindings.fabFilter.setContent {
            FABFiltersComponent(state = viewModel.filtersFabState) {
                FiltersFragment.show(viewModel.getFiltersViewModelFactory(), supportFragmentManager)
            }
        }

        bindings.searchRecyclerview.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                viewModel.onFiltersFabExpanded(dy <= 0)
            }
        })

        searchViewManager = SearchViewManager(
            rootView,
            this,
            initialQuery,
            isUserConnected = viewModel.userSession.isSignedIn(),
            tagContext = tagContext,
            tagManager = tagManager,
            luckyCartClickListener = object : ProductListAdapter.LuckyCartClickListener {
                override fun onAdClicked(luckyCartAd: LuckyCartAd) {
                    this@SearchActivity.handleLuckyCartClick(luckyCartAd)
                }
            }
        )

        autocompleteViewModel = getViewModel { autocompleteViewModelFactory.supply() }
        autocompleteViewModel.productCellListener = getProductCellListener()

        bindings.autocomplete = autocompleteViewModel
        bindings.model = viewModel
        bindings.homeGalleriesViewModel = viewModel.galleries.apply {
            listener = this@SearchActivity
            this@SearchActivity.lifecycle.addObserver(this)
            loadGalleries()
        }
        viewModel.onShelvesClick.observe(
            this,
            Observer {
                goTo(ProductUniversesActivity.createIntent(this))
            }
        )

        search_last_layout.itemAnimator = DefaultItemAnimator()

        if (showScan) {
            scan.show()
            scan_divider.show()
        } else {
            scan.go()
            scan_divider.go()
        }
        initEventTechnicalName()
        searchViewManager.setOnQueryTextListener(object : OnQueryTextListener {
            override fun onQueryTextSubmit(text: String): Boolean {
                tagManager.sendProductSearch()
                tagContext.updateSearchKeyword(text)
                tagContext.updateListName(text)
                if (::eventTechnicalName.isInitialized) {
                    tagManager.tagEvent(this@SearchActivity, eventTechnicalName, eventLabel = text)
                }
                initEventTechnicalName()
                autocompleteViewModel.saveLastQuery(text)
                setResultsMode(text)
                return true
            }

            override fun onQueryTextChange(text: String): Boolean {
                if (initialQuery.isEmpty()) {
                    autocompleteViewModel.terms = text
                } else {
                    initialQuery = ""
                }
                if (text.isNotEmpty()) {
                    scan.go(true)
                    search_last_layout.go(true)
                    scan_divider.go(true)
                } else {
                    scan.show(true)
                    scan_divider.show(false)
                    search_last_layout.show(true)
                }
                return true
            }
        })

        setUpDisplayMode(savedInstanceState)

        tagManager.sendStartDisplayProductsBySearch()
        scan.setOnClickListener {
            goTo(SearchBarCodeScannerActivity.createIntent(this), REQUEST_CODE_BARCODE_SCAN)
        }

        if (intent.hasExtra(ARG_START_SCAN)) {
            goTo(SearchBarCodeScannerActivity.createIntent(this), REQUEST_CODE_BARCODE_SCAN)
            isCommingFromHome = true
        }
        autocompleteViewModel.onClickLastQueryBehaviorSubject.observe(
            this,
            Observer {
                if (it.isNotBlank()) {
                    search_last_layout.go(true)
                    scan.go(true)
                    scan_divider.go(true)
                    tagContext.updateSearchKeyword(it)
                    setResultsMode(it)
                }
            }
        )
        viewModel.luckyCartAd.observe(this) { luckyCartAd ->
            luckyCartAd?.let {
                searchViewManager.productListViewManager.setLuckyCartBanner(
                    it,
                    BannerConfig.LUCKY_CART_BANNER_SEARCH_POSITION,
                    30
                )
            }
        }
    }

    private fun getProductCellListener(): ProductRegularListener {
        return object : ProductRegularListener {
            override fun onShoppingCartClick(model: CellProductModel, stoFormat: StoFormat?) {
                addToShoppingCart(
                    model.product,
                    tagManager = tagManager,
                    action = { quantity ->
                        viewModel.updateItemQuantity(model.product, quantity)
                    },
                    isLimitationExceeded = viewModel.isProductAdditionLimitExceededForProducts(
                        listOf(model.product)
                    ),
                    from = AUTO_COMPLETE,
                    searchProductData = SearchProductData(
                        autocompleteViewModel.getCurrentKeyword(),
                        autocompleteViewModel.getProductPosition(model.product)
                    )
                )
            }

            override fun onShoppingCartQuantityClick(
                model: CellProductModel,
                stoFormat: StoFormat?
            ) {
                QuantityPickerDialog.show(
                    activity = this@SearchActivity,
                    product = model.product,
                    quantityIncrementCount = viewModel.shoppingCart.getShoppingCartItemQuantity(
                        productId = model.product.getIdProduct()
                    ),
                    offerId = null,
                    stoFormat = stoFormat
                )
            }

            override fun onAddToFavouriteListClick(product: Product, stoFormat: StoFormat?) {
                addToShoppingCartList(product = product)
            }

            override fun onRecommendationClick(product: Product) {
                goTo(
                    RecommendationActivity.createIntent(
                        this@SearchActivity,
                        product,
                        screenName = RecommendationScreenTag.AUTOCOMPLET
                    )
                )
            }

            override fun onShowDetails(
                productItemViewModel: ProductItemViewModel,
                productCellLayout: ViewGroup,
                stoFormat: StoFormat?
            ) {
                tagManager.tagEvent(
                    this@SearchActivity,
                    getString(R.string.interaction_search_product_product_item),
                    productItemViewModel.cellModel.product.idProduit
                )
                val activityOptions = ProductDetailsActivity.makeTransitionAnimations(
                    this@SearchActivity,
                    productCellLayout
                )
                this@SearchActivity.window.applyDefaultTransitions()
                startActivity(
                    ProductDetailsActivity.createIntent(
                        this@SearchActivity,
                        productItemViewModel.cellModel.product,
                        FROM_FAVOURITE,
                        stoFormat = stoFormat
                    ),
                    activityOptions?.toBundle()
                )
            }
        }
    }

    private fun setUpDisplayMode(savedInstanceState: Bundle?) {

        if (savedInstanceState != null && !savedInstanceState?.getBoolean(
                ARG_IS_SEARCH_MODE,
                true
            )
        ) {
            searchViewManager.isSearchMode = false
            searchViewManager.searchTerms = savedInstanceState?.getString(ARG_CURRENT_TERMS) ?: ""
            setResultsMode(searchViewManager.searchTerms)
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
                    "${this::class.java.simpleName}.observeEcommerceAvailability()"
                )
            })
    }

    private fun setupContentFromEcommerceState(options: DeepLinkOptions, isEcommerce: Boolean) {
        if (!isEcommerce) {
            searchViewManager.setNotEcommerce()
            return
        }
        if (options.filters.isEmpty()) {
            setResultsMode(options.keyword)
        } else {
            disposables += viewModel.observeFiltersForQuery(options.keyword, options.filters)
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                    { filters ->
                        setResultsMode(options.keyword, filters)
                    },
                    { startActivity(intentFor<SplashScreenActivity>()) }
                )
        }
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.observeNetworkInfo()
            .filter { !it.isConnected }
            .subscribe({
                snackbars += displaySnackbar(
                    view = contentView,
                    message = R.string.search_snackbar_no_network,
                    actionLabel = R.string.search_snackbar_cta_ok,
                    duration = Snackbar.LENGTH_INDEFINITE,
                    action = { snackbar ->
                        snackbar.dismiss()
                    }
                )
            }, {
                Timber.e(it)
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.observeNetworkInfo()"
                )
            })
        if (!blockReload) {
            disposables += viewModel.productList
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ state ->
                    snackbars.forEach { it.dismiss() }
                    when {
                        state.success -> state.asSuccess().data.let { productList ->
                            productList.redirectionShopId?.let {
                                goTo(ShopActivity.createIntent(this, shopId = it))
                                finish()
                            } ?: kotlin.run {
                                tagContext.updateSearchResult(
                                    totalPageNumber = productList.totPageCount,
                                    totalResult = productList.totalProductCount
                                )
                                tagManager.trackScreenCriteo(StoSearchPage)
                                val selectedFilters =
                                    viewModel.getCurrentSelectedFilters()
                                tagFilters(selectedFilters)
                                val shouldResetRecyclerViewPosition =
                                    viewModel.shouldResetRecyclerPosition
                                viewModel.shouldResetRecyclerPosition = false
                                searchViewManager.setData(
                                    totalItemCount = productList.totalProductCount,
                                    selectedFilters = selectedFilters,
                                    items = productList.products,
                                    recalculatedTotalItemCount = productList.recalculatedTotalItemCount,
                                    // When we add it to search, uncomment this line
                                    // containsAlcoholBanner = productList.containsAlcohol ?: false)
                                    containsAlcoholBanner = false,
                                    shouldResetRecyclerViewPosition = shouldResetRecyclerViewPosition
                                )
                                tagManager.sendFinishDisplayProductsBySearch()
                                tagManager.tagScreenView(this, screenName)
                                manageRetailMedia(selectedFilters)
                            }
                        }
                        state.error -> {
                            tagContext.updateSearchResult(0, 0)
                            tagManager.trackScreenCriteo(StoSearchPage)
                            tagManager.tagScreenView(this, screenName)
                            handleError(state.asError())
                        }
                        state.loading -> searchViewManager.onLoading()
                    }
                }, {
                    Timber.e(it)
                    CrashlyticsExceptionReporter.reportNotFatalException(
                        it,
                        "${this::class.java.simpleName}.viewModel.searchResults()"
                    )
                })
        } else {
            blockReload = false
        }
        disposables += viewModel.observeShoppingCart()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(searchViewManager::updateCartView, Timber::w)

        autocompleteViewModel.listener = this

        tagContext.updatePageSort(viewModel.currentSort)
        tagContext.updatePageFilter(viewModel.getCurrentSelectedFilters())
        tagManager.tagScreenView(this, screenName)
    }

    private fun handleError(error: State.Error<ProductListResult>) {
        when (error.throwable) {
            is NotECommerceStoreException -> {
                searchViewManager.setNotEcommerce()
                tagManager.sendErrorDisplayProductsBySearch(TagError.ERROR_NO_ECOMMERCE)
            }
            else -> {
                searchViewManager.onError(getString(error.throwable.toCommonErrorStringRes()))
                tagManager.sendErrorDisplayProductsBySearch(TagError.ERROR_WS)
            }
        }
    }

    private fun manageRetailMedia(selectedFilters: List<Filter>) {
        val userAgent = this.getXanderUserAgent()
        disposables += viewModel.fetchRetailMediaFormat(selectedFilters, userAgent)
            .subscribe({ retailFormatOpt ->
                when (val retailFormat = retailFormatOpt.safeGet()) {
                    is Dyptique -> {
                        dyptiqueViewModel?.dispose()
                        dyptiqueViewModel = DyptiqueViewModel(
                            dyptique = retailFormat,
                            shoppingCart = viewModel.shoppingCart,
                            androidResources = AndroidResources(this),
                            onlinePreferences = viewModel.onlinePreferences,
                            productListener = object :
                                FavouriteProductsViewModel.ProductRegularListener {
                                override fun onShoppingCartClick(
                                    model: CellProductModel,
                                    stoFormat: StoFormat?
                                ) {
                                    (this@SearchActivity).onShoppingCartClick(model)
                                }

                                override fun onShoppingCartQuantityClick(
                                    model: CellProductModel,
                                    stoFormat: StoFormat?
                                ) {
                                    this@SearchActivity.onShoppingCartQuantityClick(model)
                                }

                                override fun onAddToFavouriteListClick(
                                    product: Product,
                                    stoFormat: StoFormat?
                                ) {
                                    this@SearchActivity.onAddToFavouriteListClick(product)
                                }

                                override fun onRecommendationClick(product: Product) {
                                }

                                override fun onShowDetails(
                                    productItemViewModel: ProductItemViewModel,
                                    productCellLayout: ViewGroup,
                                    stoFormat: StoFormat?
                                ) {
                                    this@SearchActivity.onShowDetails(
                                        productItemViewModel,
                                        productCellLayout,
                                        null
                                    )
                                }
                            },
                            retailFormatInteractionListener = object :
                                RetailFormatInteractionListener {
                                override fun onRedirectionClicked(shopId: String) {
                                    handleShopRedirection(shopId)
                                }
                            },
                            tagManager = tagManager,
                            fromCalled = retailMediaFromCalled
                        ).also {
                            searchViewManager.productListViewManager.setDyptique(it)
                            tagManager.sendRetailMediaImpression(
                                this,
                                it.retailMediaAdFormat.retailMediaAd,
                                from = retailMediaFromCalled
                            )
                        }
                    }
                    is DisplayFormat -> {
                        if (displayRetailFormat?.retailMediaAd != retailFormat.retailMediaAd) {
                            searchViewManager.productListViewManager.setDisplay(retailFormat)
                            tagManager.sendRetailMediaImpression(
                                this,
                                retailFormat.retailMediaAd,
                                from = retailMediaFromCalled
                            )
                        }
                        displayRetailFormat = retailFormat
                    }
                }
            }, {
                if (it !is DyptiqueNoNeedForUpdate) {
                    searchViewManager.productListViewManager.setDyptique(null)
                }
            })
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
        scan.go(true)
        search_last_layout.go(true)
        scan_divider.go(true)
        searchViewManager.showEmptyStateScan(barCodeText)
        viewModel.emptyResultText.set(
            resources.getString(
                R.string.search_zero_results,
                barCodeText
            )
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
        searchViewManager.hideKeyboard()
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
        tagManager.sendCancelDisplayProductsBySearch()
    }

    override fun onDestroy() {
        dyptiqueViewModel?.dispose()
        displayRetailFormat = null
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        searchViewManager.onSaveInstanceState(outState)
        outState.putBoolean(ARG_IS_SEARCH_MODE, searchViewManager.isSearchMode)
        outState.putString(ARG_CURRENT_TERMS, searchViewManager.searchTerms)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        searchViewManager.onRestoreInstanceState(savedInstanceState)
    }

    override fun onBackPressed() {
        if (isCommingFromHome) {
            finish()
        }
        if (scan.visibility == View.VISIBLE) {
            scan.go()
            scan_divider.go()
            search_last_layout.go()
        }
        if (searchViewManager.shouldDisplayResultMode) setResultsMode(
            searchViewManager.searchTerms,
            forceReload = false
        )
        else super.onBackPressed()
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
                this,
                getString(R.string.interaction_search_product_shelf_item),
                path.last().name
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
        forceReload: Boolean = true
    ) {
        butterFlyViewModel.clearFormat()
        if (searchViewManager.shouldRunSearch(currentTerms, forceReload)) {
            searchViewManager.clearContent()
            viewModel.setSearchQuery(currentTerms, filters)
        }

        currentFocus?.windowToken?.let { inputMethodManager.hideSoftInputFromWindow(it, 0) }
        searchViewManager.updateResultMode(currentTerms)
        viewModel.emptyResultText.set(
            resources.getString(
                R.string.search_zero_results,
                currentTerms
            )
        )
    }

/* ***************** */
/*  Quantity Picker  */
/* ***************** */

    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?
    ) {

        viewModel.updateItemQuantity(
            product,
            newQuantity,
            oldQuantity,
            offerId = product.marketPlace?.offerId
        )
        tagManager.sendAdjustAddToCartEvent(oldQuantity, newQuantity, product.isMarketPlace)
        tagManager.sendAddToCartECom(
            product,
            this,
            newQuantity,
            oldQuantity,
            AUTO_COMPLETE,
            searchProductData = SearchProductData(
                autocompleteViewModel.getCurrentKeyword(),
                autocompleteViewModel.getProductPosition(product)
            )
        )
    }

    private fun showQuantityPicker(product: Product, stoFormat: StoFormat?) {
        product.marketPlace?.let {
            val offerId = it.offerId
            if (offerId != null) {
                QuantityPickerDialog.show(
                    this,
                    product = product,
                    quantityIncrementCount = viewModel.getMKPCartItem(
                        idPdrouct = product.getIdProduct(offerId), offerId = offerId
                    )?.quantityIncrementCount,
                    offerId = it.offerId,
                    stoFormat = stoFormat
                )
            }
        } ?: kotlin.run {
            QuantityPickerDialog.show(
                this,
                product = product,
                quantityIncrementCount = viewModel.shoppingCart.getShoppingCartItemQuantity(
                    productId = product.getIdProduct()
                ),
                offerId = null,
                stoFormat = stoFormat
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

    override fun openRedirectCriteoButterfly(
        stoFormatOptionValue: String,
        stoFormatOptionType: StoFormatOptionType
    ) {
        openRedirectCriteo(stoFormatOptionValue, stoFormatOptionType)
    }

    override fun onRecommendationClick(product: Product) {
        goTo(
            RecommendationActivity.createIntent(
                this@SearchActivity,
                product,
                screenName = RecommendationScreenTag.SEARCH
            )
        )
    }

    override fun onShoppingCartClick(model: CellProductModel, stoFormat: StoFormat?) {
        updateMarketPlacePriceLocal(model.product)
        dialog = addToShoppingCart(
            model.product,
            tagManager = tagManager,
            action = { quantity ->
                viewModel.updateItemQuantity(
                    model.product,
                    quantity,
                    offerId = model.product.marketPlace?.offerId
                )
            },
            isLimitationExceeded = viewModel.isProductAdditionLimitExceededForProducts(
                listOf(model.product)
            ),
            from = AUTO_COMPLETE,
            searchProductData = SearchProductData(
                autocompleteViewModel.getCurrentKeyword(),
                autocompleteViewModel.getProductPosition(model.product)
            )
        )
        tagManager.sendAddToCartFromSearch(model.product)
        tagManager.sendAdjustAddToCartEvent(isMarketPlace = model.product.isMarketPlace)
    }

    override fun onShoppingCartQuantityClick(model: CellProductModel, stoFormat: StoFormat?) {
        showQuantityPicker(model.product, stoFormat)
        tagManager.sendUsedQuantityPicker()
        tagManager.sendAddToCartFromSearch(model.product)
    }

    override fun onQuickViewOpened(product: Product) {
        tagManager.sendQuickViewOpenedFromSearch(product)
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

    override fun onShowDetails(
        productItemViewModel: ProductItemViewModel,
        view: ViewGroup,
        stoFormat: StoFormat?
    ) {
        val activityOptions = ProductDetailsActivity.makeTransitionAnimations(this, view)
        this.window.applyDefaultTransitions()
        val quantity =
            viewModel.getShoppingCartItem(productItemViewModel.cellModel.product.getIdProduct())
                ?.quantityIncrementCount ?: 0
        tagManager.sendProductClickECom(
            this,
            productItemViewModel.cellModel.product,
            quantity
        )
        startActivity(
            ProductDetailsActivity.createIntent(
                this,
                productItemViewModel.cellModel.product,
                FROM_SEARCH,
                stoFormat = stoFormat
            ),
            activityOptions.toBundle()
        )
    }

    override fun onAddToFavouriteListClick(product: Product, stoFormat: StoFormat?) {
        addToShoppingCartList(product)
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem)
    }

    override fun sendScreenTag() {
        // Send Tag Manually
    }

    override fun onGallerySelected(galleryTitle: String) {
        goTo(GalleriesActivity.createIntent(this))
    }

    override fun onShopSelected(homeShop: HomeShop) {
        goTo(
            ShopActivity.createIntent(
                this, homeShop.shopId, homeShop.images.headerImageUrl
            )
        )
    }
}
