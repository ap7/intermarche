package com.intermarche.moninter.ui.productList

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.criteo.storetailsdk.view.StoFormatOptionType
import com.criteo.storetailsdk.view.models.StoFormat
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.core.product.ProductListResult
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.core.product.toSelectedFilters
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.map
import com.intermarche.moninter.ui.recommendation.RecommendationActivity
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.ProductListViewManager
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.store.shop.ProductListViewModelFactory
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.ui.widget.EmptyRecyclerView
import com.intermarche.moninter.utils.*
import com.intermarche.moninter.utils.getViewModel
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber

abstract class BaseListProductFragment<T : ProductListViewModelFactory>(@LayoutRes val layoutId: Int, val isReplace: Boolean = false) : BaseFragment(), ProductListViewManager.Callbacks {

    abstract var viewModelFactory: T
    val viewModel by lazy {
        return@lazy getViewModel {
            viewModelFactory.supply()
        }
    }
    private val disposables = CompositeDisposable()

    private val lastFilledFilterData = BehaviorSubject.create<State<Pair<List<UiFilterGroup>, Int>>>()
    private val filterData = BehaviorSubject.create<State<Pair<List<UiFilterGroup>, Int>>>()


    private lateinit var recyclerView: EmptyRecyclerView
    private lateinit var fabFilter: ExtendedFloatingActionButton
    protected lateinit var productListViewManager: ProductListViewManager
    private var delegate: Delegate? = null
    private var dialog: AlertDialog? = null

    abstract val luckyCartPosition: Int
    abstract val luckyCartRepeatAfter: Int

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


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(layoutId, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        recyclerView = view.findViewById(R.id.product_list_recyclerview)
        val headerView =  view.findViewById<View>(R.id.product_list_header)
        if (!isReplace) {
            if (FeatureFlippingConfig.isFilterButtonEnabled()) {
                fabFilter = view.findViewById(R.id.fab_fitter)
                fabFilter.setOnClickListener {
                    //TODO to change when new filters screen is available
                    delegate?.showFilters(lastFilledFilterData)
                }
                recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                    override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                        super.onScrolled(recyclerView, dx, dy)
                        if (dy != 0 && fabFilter.isExtended) {
                            fabFilter.shrink()
                        }
                    }

                    override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                        super.onScrollStateChanged(recyclerView, newState)
                        if (newState == RecyclerView.SCROLL_STATE_IDLE && !fabFilter.isExtended) {
                            fabFilter.extend()
                        }
                    }
                })

             }
        }
        productListViewManager = ProductListViewManager(recyclerView,
                                                        view.findViewById(R.id.product_list_emptyview),
                                                        headerView,
                                                        view.findViewById(R.id.product_list_progressbar),
                                                        this,
                                                        filterEnabled = true,
                                                        sortOrderEnabled = true,
                                                        headerEnabled = true,
                                                        isProductReplace = isReplace,
                                                        isUserConnected = viewModel.userSession.isSignedIn(),
                                                        tagContext = tagContext,
                                                        tagManager = tagManager)
        viewModel.alertUserToConnect.observe(viewLifecycleOwner, {
            if (it == true) {
                activity?.displaySnackbar(string.alert_to_connect_add_to_cart)
            }
        })


    }

    private fun setupBanner() {
        disposables += viewModel.loadLuckyCartBanner(getIdLuckyCart())
                .subscribe({ banner ->
                               productListViewManager.setLuckyCartBanner(banner, luckyCartPosition, luckyCartRepeatAfter)
                               activity?.let { context ->
                                   if (context is NavigableActivity) {
                                       context.addLuckyCartClick(banner)
                                   }
                               }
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
                               filterData.onNext(state.map { products -> Pair(products.filters, products.totalProductCount) })
                               when {
                                   state.loading -> onLoading()
                                   state.success -> {
                                       onSuccess(state.asSuccess().data)
                                       lastFilledFilterData.onNext(state.map { products -> Pair(products.filters, products.totalProductCount) })

                                   }
                                   state.error -> onError(state.asError().throwable)
                               }
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.productList()")
                           })

        setCategory()
        disposables += lastFilledFilterData.subscribe({ state ->
            if (state is State.Success) {
                val availableFilters = state.data.first.flatMap { it.filters }
                if (::fabFilter.isInitialized) {
                    if (availableFilters.isNotEmpty()) {
                        fabFilter.text = MonInterApplication.getStringI18N(R.string.filter_fab_button_text, availableFilters.count { it.isSelected })
                        if (fabFilter.isGone) {
                            fabFilter.show()
                            fabFilter.extend()
                        }
                    } else if (fabFilter.isVisible) {
                            fabFilter.hide()
                        }
                    }
                }
        }, {

        })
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
        tagManager.sendFilterTypesUsage(productListResult.filters.toSelectedFilters().toSet())
        productListViewManager.setData(totalItemCount = productListResult.totalProductCount,
                                       filterCount = productListResult.filters.size,
                                       selectedFilters = productListResult.filters.toSelectedFilters(),
                                       items = productListResult.products,
                                       containsAlcoholBanner = productListResult.containsAlcohol
                                               ?: false)
    }


    private fun onLoading() {
        productListViewManager.onLoading()
    }

    private fun onError(error: Throwable) {
        productListViewManager.onError(getString(error.toCommonErrorStringRes()))
    }

    abstract fun sendAddToCart(product: Product)
    override fun onShoppingCartClick(model: CellProductModel, stoFormat: StoFormat?) {
        dialog = activity?.addToShoppingCart(model.product, tagManager = tagManager, action = { quantity ->
            viewModel.updateItemQuantity(model.product, quantity, offerId = model.product.marketPlace?.offerId)
        }, isLimitationExceeded = viewModel.isProductAdditionLimitExceededForProducts(listOf(model.product)))
        tagManager.sendAdjustAddToCartEvent(isMarketPlace = model.product.isMarketPlace)
        sendAddToCart(model.product)
    }

    override fun onShoppingCartQuantityClick(model: CellProductModel, stoFormat: StoFormat?) {
        delegate?.showQuantityPicker(model.product, model.offerId, stoFormat)
        tagManager.sendUsedQuantityPicker()
        sendAddToCart(model.product)

    }

    override fun onQuickViewOpened(product: Product) {

    }

    override fun onFlashSaleFinished(productId: String) {
        viewModel.removeFlashSaleFromShoppingCart(productId)
    }

    override fun openRedirectCriteoButterfly(stoFormatOptionValue: String, stoFormatOptionType: StoFormatOptionType) {
        activity?.openRedirectCriteo(stoFormatOptionValue, stoFormatOptionType)
    }

    override fun onRecommendationClick(product: Product) {
        activity?.let {
            goTo(RecommendationActivity.createIntent(it, product))

        }
    }

    override fun onAddToFavouriteListClick(product: Product) {
        requireActivity().let {
            tagManager.sendAddToSHoppingListInteractionEvent(it, product.idProduit)
        }
        ChooseBetweenShoppingListsDialogFragment.newInstance(product = product, fragmentManager = childFragmentManager)

    }

    override fun onSortClick() {
        delegate!!.showSort()
    }

    override fun onFilterClick() {
        delegate!!.showFilters(lastFilledFilterData)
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

    override fun onShowDetails(productItemViewModel: ProductItemViewModel, productCellLayout: ViewGroup, stoFormat: StoFormat?) {
        delegate?.onShowDetails(productItemViewModel, productCellLayout, stoFormat)
    }

    /* ***************** */
    /*      Filters      */
    /* ***************** */

    fun applyFilters(filters: List<UiFilterGroup>) {
        sendScreenTag()
        productListViewManager.onLoading()
        viewModel.setFilters(filters)
    }

    /* ***************** */
    /*        Sort       */
    /* ***************** */

    fun applySort(sort: Sort) {
        tagContext.updatePageSort(sort)
        productListViewManager.onLoading()
        productListViewManager.shouldResetRecyclerPosition.set(true)
        viewModel.setSort(sort)
    }


    /* ***************** */
    /*      Delegate     */
    /* ***************** */

    interface Delegate {
        fun showQuantityPicker(product: Product, offerId: String?, stoFormat: StoFormat?)
        fun showFilters(data: Observable<State<Pair<List<UiFilterGroup>, Int>>>)
        fun showSort()
        fun onShowDetails(productItemViewModel: ProductItemViewModel, view: ViewGroup, stoFormat: StoFormat?)
    }
}
