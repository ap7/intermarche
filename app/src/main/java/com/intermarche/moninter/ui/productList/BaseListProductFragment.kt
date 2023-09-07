package com.intermarche.moninter.ui.productList

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.appcompat.app.AlertDialog
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle.State
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.product.ProductListResult
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.retailmedia.AdTrackingMetaData
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.addToShoppingCartList
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.product.families.view.wine.WineProposalActivity
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.recommendation.RecommendationActivity
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.ui.shared.viewmodel.WineProposalViewModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.ProductListAdapter
import com.intermarche.moninter.ui.shared.views.product.ProductListViewManager
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.shared.views.product.filter.FABFiltersComponent
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import com.intermarche.moninter.ui.shared.views.product.filter.showFilterFragment
import com.intermarche.moninter.ui.store.shop.ProductListViewModelFactory
import com.intermarche.moninter.ui.utils.clickhandler.handleLuckyCartClick
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.ui.widget.EmptyRecyclerView
import com.intermarche.moninter.ui.wine.WinePartnerProvider
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

@Suppress("TooManyFunctions")
abstract class BaseListProductFragment<T : ProductListViewModelFactory>(
    @LayoutRes val layoutId: Int,
    val isReplace: Boolean = false,
) : BaseFragment(), ProductListViewManager.Callbacks {
    @Inject
    lateinit var wineProvider: WinePartnerProvider

    protected val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
    protected val uiDispatcher: CoroutineDispatcher = Dispatchers.Main
    abstract var viewModelFactory: T
    val viewModel by lazy {
        return@lazy getViewModel {
            viewModelFactory.supply()
        }
    }
    protected val disposables = CompositeDisposable()

    protected lateinit var recyclerView: EmptyRecyclerView
    protected lateinit var productListViewManager: ProductListViewManager
    private var delegate: Delegate? = null
    private var dialog: AlertDialog? = null

    abstract val luckyCartPosition: Int
    abstract val luckyCartRepeatAfter: Int
    abstract val recommendationScreenTag: RecommendationScreenTag?

    abstract fun injectViewModel()
    override fun onAttach(context: Context) {
        super.onAttach(context)
        injectViewModel()
        delegate = activity as Delegate
    }

    override fun onDetach() {
        delegate = null
        if (::productListViewManager.isInitialized) {
            productListViewManager.clearTimersFlashSale()
        }
        super.onDetach()
    }

    abstract fun getIdLuckyCart(): String

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(layoutId, container, false)
    }

    @Suppress("LongMethod")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        recyclerView = view.findViewById(R.id.product_list_recyclerview)
        viewModel.resetListState.observe(viewLifecycleOwner) {
            productListViewManager.fullScrolled = false
        }
        val headerView = view.findViewById<View>(R.id.product_list_header)

        view.findViewById<ComposeView>(R.id.fab_filter)?.setContent {
            FABFiltersComponent(state = viewModel.filtersFabState) {
                disposables.clear()
                injector.initializeFilterComponent(viewModel, Mode.Category())
                requireActivity().showFilterFragment(
                    filterUseCase = viewModel,
                    fragmentManager = parentFragmentManager,
                    mode = viewModel.modeFilter,
                )
            }
        }
        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                viewModel.onFiltersFabExpanded(dy <= 0)
            }
        })

        productListViewManager = ProductListViewManager(
            recyclerView = recyclerView,
            emptyView = view.findViewById(R.id.product_list_emptyview),
            headerView = headerView,
            progressBar = view.findViewById(R.id.product_list_progressbar),
            callbacks = this,
            filterEnabled = true,
            headerEnabled = true,
            tagManager = tagManager,
            isUserConnected = viewModel.userSession.isSignedIn(),
            luckyCartClickListener = object : ProductListAdapter.LuckyCartClickListener {
                override fun onAdClicked(luckyCartAd: LuckyCartAd) {
                    activity?.handleLuckyCartClick(luckyCartAd)
                }
            },
            lifecycle = viewLifecycleOwner.lifecycle,
        ) { cellProductActions, cellProductModel ->
            when (cellProductActions) {
                CellProductActions.PRODUCT -> {
                    activity?.goTo(
                        ProductDetailsActivity.createIntent(
                            requireContext(),
                            cellProductModel.product,
                            null,
                        ),
                    )
                }

                CellProductActions.SHOPPING_LIST -> {
                    (activity as? BaseActivity)?.addToShoppingCartList(
                        product = cellProductModel.product,
                    )
                }

                CellProductActions.ADD_CART -> {
                    onShoppingCartClick(cellProductModel, null)
                }

                CellProductActions.ADD_CART_QUANTITY -> onShoppingCartQuantityClick(
                    cellProductModel,
                    null,
                )

                CellProductActions.ALTERNATIVES -> onRecommendationClick(
                    cellProductModel.product,
                )

                CellProductActions.DELETE -> {
                    // Nothing to Do
                }

                CellProductActions.COMMENT -> {
                    // Nothing to Do
                }
            }
        }

        registerToWineProposal()
    }

    private fun registerToWineProposal() {
        viewLifecycleOwner.lifecycleScope.launch(backgroundDispatcher) {
            viewLifecycleOwner.repeatOnLifecycle(State.RESUMED) {
                viewModel.wineProposalState.collectLatest { wineUiData ->
                    val wineProposalViewModel = wineUiData?.let {
                        WineProposalViewModel(
                            wineProposalUiData = it,
                            redirectHandler = { wineItem ->
                                goTo(
                                    WineProposalActivity.createIntent(
                                        requireContext(),
                                        wineItem,
                                    ),
                                )
                            },
                        )
                    }
                    withContext(uiDispatcher) {
                        if (wineProposalViewModel != null) {
                            wineProvider.trackWineProposalImpression()
                        }
                        productListViewManager.updateWineProposal(wineProposalViewModel)
                    }
                }
            }
        }
    }

    private fun setupBanner() {
        disposables += viewModel.loadLuckyCartBanner(getIdLuckyCart())
            .subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
            .subscribe({ banner ->
                productListViewManager.setLuckyCartBanner(
                    banner,
                    luckyCartPosition,
                    luckyCartRepeatAfter,
                )
            }, {
                Timber.i(it)
            })
    }

    abstract suspend fun shouldAddLuckyCart(): Boolean
    abstract fun setCategory()

    override fun onResume() {
        super.onResume()
        setCategory()
        initDisposables()
    }

    fun initDisposables() {
        disposables += viewModel.productList.distinctUntilChanged().subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread()).subscribe({ state ->
                when {
                    state.loading -> onLoading()
                    state.success -> {
                        onSuccess(state.asSuccess().data)
                    }

                    state.error -> onError(state.asError().throwable)
                }
            }, {
                Timber.e(it)
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.productList()",
                )
            })
        lifecycleScope.launch {
            if (shouldAddLuckyCart()) setupBanner()
        }
    }

    override fun onPause() {
        disposables.clear()
        dialog?.dismiss()
        dialog = null
        super.onPause()
    }

    /* ***************** */
    /*    View Manager   */
    /* ***************** */

    private fun onSuccess(productListResult: ProductListResult) {
        val selectedFilters = viewModel.getCurrentSelectedFilters()
        tagManager.sendFilterTypesUsage(selectedFilters.toSet())
        val shouldResetRecyclerViewPosition = viewModel.shouldResetRecyclerPosition
        viewModel.shouldResetRecyclerPosition = false
        productListViewManager.setData(
            selectedFilters = selectedFilters,
            items = productListResult.products,
            containsAlcoholBanner = productListResult.containsAlcohol,
            shouldResetRecyclerPosition = shouldResetRecyclerViewPosition,
            forceUpdate = viewModel.forceUpdate,
        )
        if (viewModel.forceUpdate) {
            viewModel.forceUpdate = false
        }
        if (productListResult.lastPageIndex == productListResult.totPageCount) {
            productListViewManager.fullScrolled = true
        }
        manageRetailMedia(selectedFilters)
    }

    open fun manageRetailMedia(selectedFilters: List<Query.Filter>) {
        if (!FeatureFlippingConfig.isRetailMediaListEnabled()) return
    }

    private fun onLoading() {
        productListViewManager.onLoading()
    }

    private fun onError(error: Throwable) {
        productListViewManager.onError(getString(error.toCommonErrorStringRes()))
    }

    fun onShoppingCartClick(model: CellProductModel, adTrackingMetaData: AdTrackingMetaData?) {
        dialog = activity?.addToShoppingCart(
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
            adTrackingMetaData = adTrackingMetaData,
        )
    }

    fun onShoppingCartQuantityClick(
        model: CellProductModel,
        adTrackingMetaData: AdTrackingMetaData?,
    ) {
        delegate?.showQuantityPicker(
            product = model.product,
            offerId = model.offerId,
            adTrackingMetaData = adTrackingMetaData,
        )
    }

    override fun onFlashSaleFinished(productId: String) {
        viewModel.removeFlashSaleFromShoppingCart(productId)
    }

    fun onRecommendationClick(product: Product) {
        activity?.let {
            goTo(
                RecommendationActivity.createIntent(
                    it,
                    product,
                    screenName = recommendationScreenTag,
                ),
            )
        }
    }

    fun onAddToFavouriteListClick(product: Product) {
        addToShoppingCartList(product = product)
    }

    override fun onNextPageRequested() {
        viewModel.nextPage()
    }

    override fun onRetryRequested() {
        viewModel.retry()
    }

    override fun onFilterDelete(filter: Query.Filter) {
        viewModel.removeFilter(filter)
    }

    /* ***************** */
    /*      Delegate     */
    /* ***************** */

    interface Delegate {
        fun showQuantityPicker(
            product: Product,
            offerId: String?,
            adTrackingMetaData: AdTrackingMetaData?,
        )
    }
}
