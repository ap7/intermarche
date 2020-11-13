package com.intermarche.moninter.ui.product.families.view

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.criteo.storetailsdk.view.StoFormatOptionType
import com.intermarche.moninter.R
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.core.product.toSelectedFilters
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.Filter
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.*
import com.intermarche.moninter.ui.criteo.ButterflyViewModel
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.product.families.ProductListViewModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.ProductListViewManager
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.ui.widget.EmptyRecyclerView
import com.intermarche.moninter.utils.HIGHLIGHT_LIST
import com.intermarche.moninter.utils.TapTargetUtils
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.openRedirectCriteo
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber
import java.lang.Exception
import javax.inject.Inject

class ProductFamilyFragment : BaseFragment(), ProductListViewManager.Callbacks {


    companion object {
        private const val ARG_FAMILY_CATEGORY = "x-family-category"
        private const val ARG_UNIVERSE_CATEGORY = "x-universe-category"
        private const val ARG_SHELF_CATEGORY = "x-shelf-category"

        fun newInstance(category: ProductCategory, shelf: ProductCategory, universe: ProductCategory) = ProductFamilyFragment().apply {
            arguments = Bundle().apply {
                putParcelable(ARG_FAMILY_CATEGORY, category)
                putParcelable(ARG_SHELF_CATEGORY, shelf)
                putParcelable(ARG_UNIVERSE_CATEGORY, universe)
            }
        }

    }

    @Inject lateinit var viewModel: ProductListViewModel
    private val disposables = CompositeDisposable()

    private val filterData = BehaviorSubject.create<State<Pair<List<UiFilterGroup>, Int>>>()

    private lateinit var family: ProductCategory
    private lateinit var shelf: ProductCategory
    private lateinit var universe: ProductCategory

    private lateinit var recyclerView: EmptyRecyclerView
    private lateinit var productListViewManager: ProductListViewManager
    private lateinit var sharedViewModel: ButterflyViewModel
    private var delegate: Delegate? = null
    private var dialog: AlertDialog? = null


    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requiredArguments {
            family = getParcelable(ARG_FAMILY_CATEGORY)!!
            shelf = getParcelable(ARG_SHELF_CATEGORY)!!
            universe = getParcelable(ARG_UNIVERSE_CATEGORY)!!
        }

    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        activity?.injector?.appComponent()?.inject(this)
        delegate = activity as Delegate

    }

    override fun onDetach() {
        delegate = null
        if (::productListViewManager.isInitialized) {
            productListViewManager.clearTimersFlashSale()

        }
        super.onDetach()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.product_families_fragment, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        try {
            activity?.let {
                sharedViewModel = ViewModelProviders.of(it).get(ButterflyViewModel::class.java)
                sharedViewModel.stoFormat.observe(it, Observer { butterFlyModel ->
                    productListViewManager.addCriteoButterFly(butterFlyModel)
                })


            }

        } catch (e: Exception) {
            Timber.e(e)
            CrashlyticsExceptionReporter.reportNotFatalException(e, "ProductFamilyFragment init criteo")
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        recyclerView = view.findViewById(R.id.product_list_recyclerview)
        productListViewManager = ProductListViewManager(recyclerView,
                                                        view.findViewById(R.id.product_list_emptyview),
                                                        view.findViewById(R.id.product_list_header),
                                                        view.findViewById(R.id.product_list_progressbar),
                                                        this,
                                                        isUserConnected = viewModel.userSession.isSignedIn(),
                                                        tagContext = tagContext,
                                                        tagManager = tagManager).apply { onLoading() }


    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.productList
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ state ->
                               filterData.onNext(state.map { products -> Pair(products.filters, products.totalProductCount) })
                               when {
                                   state.success -> state.asSuccess().data.let { productList ->
                                       val selectedFilters = productList.filters.toSelectedFilters()
                                       tagSelectedFilters(selectedFilters)
                                       productListViewManager.setData(totalItemCount = productList.totalProductCount,
                                                                      filterCount = productList.filters.size,
                                                                      selectedFilters = selectedFilters,
                                                                      items = productList.products)
                                   }
                                   state.error -> state.asError().throwable.let { error -> productListViewManager.onError(error.toCommonErrorString(resources)) }
                               }
                           }, {
                               Timber.e(it.toString())
                           })
        viewModel.setCategory(family.id)

        disposables += viewModel.loadLuckyCartBanner(shelf.id.toString()).subscribe({ banner ->
                                                                                        productListViewManager.setLuckyCartBanner(banner, 5, 30)
                                                                                        activity.let { context ->
                                                                                            if (context is NavigableActivity) {
                                                                                                context.addLuckyCartClick(banner)
                                                                                            }
                                                                                        }
                                                                                    }, {
                                                                                        Timber.e(it)
                                                                                    })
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

    override fun onShoppingCartClick(model: CellProductModel) {
        dialog = requireActivity().addToShoppingCart(model.product, tagManager = tagManager, action = { quantity ->
            viewModel.updateItemQuantity(model.product, quantity, offerId = model.product.marketPlace?.offerId)
        }, isLimitationExceeded = viewModel.isProductAdditionLimitExceededForProducts(listOf(model.product)))
        tagManager.sendAddToCartFromUniverses(product = model.product,
                                              familyName = family.name,
                                              shelfName = shelf.name,
                                              universeName = universe.name
        )
        tagManager.sendAdjustAddToCartEvent(isMarketPlace = model.product.isMarketPlace)
    }

    override fun onShoppingCartQuantityClick(model: CellProductModel) {
        delegate!!.showQuantityPicker(model.product, model.offerId)
        tagManager.sendUsedQuantityPicker()
        tagManager.sendAddToCartFromUniverses(product = model.product,
                                              familyName = family.name,
                                              shelfName = shelf.name,
                                              universeName = universe.name
        )
    }

    override fun onInnitDisplayed(view: View) {
        (activity as? AppCompatActivity)?.let {
            TapTargetUtils.showHighlight(it, HIGHLIGHT_LIST, view, R.string.score_highlight_product_1_title, R.string.score_highlight_product_1_desc)
        }
    }

    override fun onFlashSaleFinished(productId: String) {
        viewModel.removeFlashSaleFromShoppingCart(productId)
    }

    override fun onQuickViewOpened(product: Product) {
        tagManager.sendQuickViewOpenedFromFamily(
                product = product,
                universe = universe.name,
                shelf = shelf.name,
                family = family.name
        )
    }

    override fun openRedirectCriteoButterfly(stoFormatOptionValue: String, stoFormatOptionType: StoFormatOptionType) {
        activity?.openRedirectCriteo(stoFormatOptionValue, stoFormatOptionType)
    }

    override fun onSortClick() {
        delegate!!.showSort()
    }

    override fun onFilterClick() {
        delegate!!.showFilters(filterData)
    }

    override fun onNextPageRequested() {
        viewModel.nextPage()
    }

    override fun onRetryRequested() {
        viewModel.retrySearch()
    }

    override fun onFilterDelete(filter: Query.Filter) {
        viewModel.removeFilter(filter)
    }

    override fun onShowDetails(product: Product, view: ProductCellLayout) {
        delegate?.onShowDetails(product, view)
        tagManager.sendProductDetailsOutOfAllPromotions()
    }

    override fun onAddToShoppingListClick(product: Product) {
        requireActivity().let {
            tagManager.sendAddToSHoppingListInteractionEvent(it, product.idProduit)
        }
        fragmentManager?.let {
            ChooseBetweenShoppingListsDialogFragment.newInstance(product = product, fragmentManager = it)
        }
    }


    /* ***************** */
    /*      Filters      */
    /* ***************** */

    fun applyFilters(filters: List<UiFilterGroup>) {
        sendScreenTag()
        productListViewManager.onLoading()
        viewModel.setFilters(filters)
    }

    private fun tagSelectedFilters(selectedFilters: List<Filter>) {
        val filters = selectedFilters.toSet()
        tagManager.sendFilterTypesUsage(filters)
    }

    /* *********************************************
     * Sort
     * *********************************************/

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
        fun showQuantityPicker(product: Product, offerId: String?)
        fun showFilters(data: Observable<State<Pair<List<UiFilterGroup>, Int>>>)
        fun showSort()
        fun onShowDetails(product: Product, view: ProductCellLayout)
    }


}
