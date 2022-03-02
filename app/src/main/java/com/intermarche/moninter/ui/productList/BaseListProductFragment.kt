package com.intermarche.moninter.ui.productList

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.appcompat.app.AlertDialog
import androidx.compose.ui.platform.ComposeView
import androidx.recyclerview.widget.RecyclerView
import com.criteo.storetailsdk.view.StoFormatOptionType
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.core.product.ProductListResult
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.addToShoppingCartList
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.recommendation.RecommendationActivity
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.ProductListAdapter
import com.intermarche.moninter.ui.shared.views.product.ProductListViewManager
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.shared.views.product.filter.FABFiltersComponent
import com.intermarche.moninter.ui.shared.views.product.filter.FiltersFragment
import com.intermarche.moninter.ui.store.shop.ProductListViewModelFactory
import com.intermarche.moninter.ui.utils.clickhandler.handleLuckyCartClick
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.ui.widget.EmptyRecyclerView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.openRedirectCriteo
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

@Suppress("TooManyFunctions")
abstract class BaseListProductFragment<T : ProductListViewModelFactory>(
    @LayoutRes val layoutId: Int,
    val isReplace: Boolean = false,
) : BaseFragment(), ProductListViewManager.Callbacks {

    abstract var viewModelFactory: T
    val viewModel by lazy {
        return@lazy getViewModel {
            viewModelFactory.supply()
        }
    }
    private val disposables = CompositeDisposable()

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
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(layoutId, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        recyclerView = view.findViewById(R.id.product_list_recyclerview)
        val headerView = view.findViewById<View>(R.id.product_list_header)

        view.findViewById<ComposeView>(R.id.fab_filter)?.setContent {
            FABFiltersComponent(state = viewModel.filtersFabState) {
                FiltersFragment.show(
                    viewModel.getFiltersViewModelFactory(),
                    parentFragmentManager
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
            recyclerView,
            view.findViewById(R.id.product_list_emptyview),
            headerView,
            view.findViewById(R.id.product_list_progressbar),
            this,
            filterEnabled = true,
            headerEnabled = true,
            tagContext = tagContext,
            tagManager = tagManager,
            isProductReplace = isReplace,
            isUserConnected = viewModel.userSession.isSignedIn(),
            object : ProductListAdapter.LuckyCartClickListener {
                override fun onAdClicked(luckyCartAd: LuckyCartAd) {
                    activity?.handleLuckyCartClick(luckyCartAd)
                }
            }
        )
        viewModel.alertUserToConnect.observe(viewLifecycleOwner) {
            if (it == true) {
                activity?.displaySnackbar(string.alert_to_connect_add_to_cart)
            }
        }
    }

    private fun setupBanner() {
        disposables += viewModel.loadLuckyCartBanner(getIdLuckyCart())
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ banner ->
                productListViewManager.setLuckyCartBanner(
                    banner,
                    luckyCartPosition,
                    luckyCartRepeatAfter
                )
            }, {
                Timber.i(it)
            })
    }

    abstract fun shouldAddLuckyCart(): Boolean
    abstract fun setCategory()

    override fun onResume() {
        super.onResume()
        disposables += viewModel.productList
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ state ->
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
                    "${this::class.java.simpleName}.productList()"
                )
            })

        setCategory()
        if (shouldAddLuckyCart()) setupBanner()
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
            totalItemCount = productListResult.totalProductCount,
            selectedFilters = selectedFilters,
            items = productListResult.products,
            containsAlcoholBanner = productListResult.containsAlcohol,
            shouldResetRecyclerPosition = shouldResetRecyclerViewPosition
        )
        manageRetailMedia(selectedFilters)
    }

    open fun manageRetailMedia(selectedFilters: List<Query.Filter>) {
    }

    private fun onLoading() {
        productListViewManager.onLoading()
    }

    private fun onError(error: Throwable) {
        productListViewManager.onError(getString(error.toCommonErrorStringRes()))
    }

    abstract fun sendAddToCart(product: Product)
    override fun onShoppingCartClick(model: CellProductModel, stoFormat: StoFormat?) {
        dialog = activity?.addToShoppingCart(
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
            )
        )
        tagManager.sendAdjustAddToCartEvent(isMarketPlace = model.product.isMarketPlace)
        sendAddToCart(model.product)
    }

    override fun onShoppingCartQuantityClick(model: CellProductModel, stoFormat: StoFormat?) {
        delegate?.showQuantityPicker(model.product, model.offerId, stoFormat)
        tagManager.sendUsedQuantityPicker()
        sendAddToCart(model.product)
    }

    override fun onQuickViewOpened(product: Product) {
        // Nothing to show
    }

    override fun onFlashSaleFinished(productId: String) {
        viewModel.removeFlashSaleFromShoppingCart(productId)
    }

    override fun openRedirectCriteoButterfly(
        stoFormatOptionValue: String,
        stoFormatOptionType: StoFormatOptionType
    ) {
        activity?.openRedirectCriteo(stoFormatOptionValue, stoFormatOptionType)
    }

    override fun onRecommendationClick(product: Product) {
        activity?.let {
            goTo(
                RecommendationActivity.createIntent(
                    it,
                    product,
                    screenName = recommendationScreenTag
                )
            )
        }
    }

    override fun onAddToFavouriteListClick(product: Product, stoFormat: StoFormat?) {
        (activity as? BaseActivity)?.addToShoppingCartList(product = product)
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

    override fun onShowDetails(
        productItemViewModel: ProductItemViewModel,
        productCellLayout: ViewGroup,
        stoFormat: StoFormat?
    ) {
        delegate?.onShowDetails(productItemViewModel, productCellLayout, stoFormat)
    }

    /* ***************** */
    /*      Delegate     */
    /* ***************** */

    interface Delegate {
        fun showQuantityPicker(product: Product, offerId: String?, stoFormat: StoFormat?)
        fun onShowDetails(
            productItemViewModel: ProductItemViewModel,
            view: ViewGroup,
            stoFormat: StoFormat?
        )
    }
}
