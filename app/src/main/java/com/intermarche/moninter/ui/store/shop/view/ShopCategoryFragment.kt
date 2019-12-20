package com.intermarche.moninter.ui.store.shop.view

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import com.intermarche.moninter.R
import com.intermarche.moninter.core.product.ProductListResult
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.core.product.toSelectedFilters
import com.intermarche.moninter.data.advertisement.AdClickAction
import com.intermarche.moninter.data.advertisement.AdPartner.LUCKY_CART
import com.intermarche.moninter.data.advertisement.Banner
import com.intermarche.moninter.data.advertisement.OnAdClickListener
import com.intermarche.moninter.data.advertisement.OnAdResultListener
import com.intermarche.moninter.domain.advertisement.AdsEmplacements
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.map
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.ProductListViewManager
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.store.shop.ProductListViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.ui.widget.EmptyRecyclerView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber
import javax.inject.Inject

class ShopCategoryFragment : BaseFragment(), ProductListViewManager.Callbacks {

    companion object {
        private const val ARG_SHOP = "x-shop"
        private const val ARG_CATEGORY = "x-category"
        private const val PROMOTIONS_ID = "1332"

        fun newInstance(shop: Shop, category: Shop.Category) = ShopCategoryFragment().apply {
            arguments = Bundle().apply {
                putParcelable(ARG_SHOP, shop)
                putParcelable(ARG_CATEGORY, category)
            }
        }
    }

    @Inject lateinit var viewModel: ProductListViewModel
    private val disposables = CompositeDisposable()
    private val luckyCartDisposable = CompositeDisposable()

    private val lastFilledFilterData = BehaviorSubject.create<State<Pair<List<UiFilterGroup>, Int>>>()
    private val filterData = BehaviorSubject.create<State<Pair<List<UiFilterGroup>, Int>>>()

    private lateinit var parentShop: Shop
    private lateinit var parentCategory: Shop.Category

    private lateinit var recyclerView: EmptyRecyclerView
    private lateinit var productListViewManager: ProductListViewManager
    private var delegate: Delegate? = null
    private var dialog: AlertDialog? = null


    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requiredArguments {
            parentShop = getParcelable(ARG_SHOP)
            parentCategory = getParcelable(ARG_CATEGORY)
        }
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        injector.appComponent().inject(this)
        delegate = activity as Delegate
    }

    override fun onDetach() {
        delegate = null
        super.onDetach()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.product_shop_categories_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        recyclerView = view.findViewById(R.id.product_list_recyclerview)
        productListViewManager = ProductListViewManager(recyclerView,
                                                        view.findViewById(R.id.product_list_emptyview),
                                                        view.findViewById(R.id.product_list_header),
                                                        view.findViewById(R.id.product_list_progressbar),
                                                        this,
                                                        filterEnabled = true,
                                                        sortOrderEnabled = true,
                                                        headerEnabled = true,
                                                        isUserConnected = viewModel.userSession.isSignedIn(),
                                                        tagContext = tagContext)

        if (isPromotion()) loadBanner()
    }

    private fun isPromotion(): Boolean {
        return parentShop.shopId == PROMOTIONS_ID
    }

    private fun loadBanner() {
        viewModel.adsFactory.loadBanner(LUCKY_CART, parentShop.shopId, AdsEmplacements.PAGE_HOME, object : OnAdResultListener {
            override fun onAdReady(banner: Banner) {
                setupBanner(banner)
            }

            override fun onError(message: String) {
                productListViewManager.setLuckyCartBanner(null)
            }
        })
    }

    private fun setupBanner(banner: Banner) {
        productListViewManager.setLuckyCartBanner(banner)
        productListViewManager.setLuckyCartClick(object : OnAdClickListener {
            override fun onAdClicked(clickAction: AdClickAction) {
                activity?.let { context ->
                    when (clickAction.type) {
                        AdClickAction.TYPE_BOUTIQUES -> {
                            goTo(ShopActivity.createIntent(context, clickAction.ref, clickAction.src))
                        }
                    }
                }
            }
        })
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.productList
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ state ->
                               filterData.onNext(state.map { products -> Pair(products.filters, products.totalProductCount) })
                               when {
                                   state.loading -> onLoading()
                                   state.success -> {
                                       lastFilledFilterData.onNext(state.map { products -> Pair(products.filters, products.totalProductCount) })
                                       onSuccess(state.asSuccess().data)
                                   }
                                   state.error -> onError(state.asError().throwable)
                               }
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.productList()")
                           })
        viewModel.setCategory(parentShop, parentCategory.id)
    }

    override fun onPause() {
        disposables.clear()
        dialog?.dismiss()
        dialog = null
        super.onPause()
    }

    override fun onDestroy() {
        viewModel.adsFactory.dismissResults()
        super.onDestroy()
    }

    /* ***************** */
    /*    View Manager   */
    /* ***************** */

    private fun onSuccess(productListResult: ProductListResult) {
        productListViewManager.setData(totalItemCount = productListResult.totalProductCount,
                                       filterCount = productListResult.filters.size,
                                       selectedFilters = productListResult.filters.toSelectedFilters(),
                                       items = productListResult.products,
                                       lastPageIndex = productListResult.lastPageIndex)
    }

    private fun onLoading() {
        productListViewManager.onLoading()
    }

    private fun onError(error: Throwable) {
        productListViewManager.onError(getString(error.toCommonErrorStringRes()))
    }

    override fun onShoppingCartClick(model: ProductCellLayout.Model) {
        dialog = activity!!.addToShoppingCart(model.product, tagManager = tagManager, action = { quantity ->
            viewModel.updateItemQuantity(model.product, quantity)
        })
        tagManager.sendAddToCartFromShop(model.product)
        tagManager.sendAdjustAddToCartEvent()
    }

    override fun onShoppingCartQuantityClick(model: ProductCellLayout.Model) {
        delegate!!.showQuantityPicker(model.product)
        tagManager.sendUsedQuantityPicker()
        tagManager.sendAddToCartFromShop(model.product)
    }

    override fun onQuickViewOpened(product: Product) {
        // TODO tag
    }

    override fun onAddToShoppingListClick(product: Product) {
        ChooseBetweenShoppingListsDialogFragment.newInstance(product = product, fragmentManager = fragmentManager)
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

    override fun onShowDetails(product: Product, view: ProductCellLayout) {
        delegate?.onShowDetails(product, view)
    }

    /* ***************** */
    /*      Filters      */
    /* ***************** */

    fun applyFilters(filters: List<UiFilterGroup>) {
        viewModel.setFilters(filters)
    }


    /* ***************** */
    /*        Sort       */
    /* ***************** */

    fun applySort(sort: Sort) {
        productListViewManager.shouldResetRecyclerPosition.set(true)
        viewModel.setSort(sort)
    }


    /* ***************** */
    /*      Delegate     */
    /* ***************** */

    interface Delegate {
        fun showQuantityPicker(product: Product)
        fun showFilters(data: Observable<State<Pair<List<UiFilterGroup>, Int>>>)
        fun showSort()
        fun onShowDetails(product: Product, view: ProductCellLayout)
    }
}
