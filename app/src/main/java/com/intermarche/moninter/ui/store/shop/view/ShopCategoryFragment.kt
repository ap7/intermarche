package com.intermarche.moninter.ui.store.shop.view

import android.content.Context
import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v7.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.core.product.ProductListResult
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.core.product.toSelectedFilters
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.DEFAULT_PAGE_SIZE
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendAddToCartFromShop
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.map
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.ProductListViewManager
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.store.shop.ProductListViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.ui.widget.EmptyRecyclerView
import com.intermarche.moninter.utils.injector
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.subjects.BehaviorSubject
import javax.inject.Inject

class ShopCategoryFragment : Fragment(), ProductListViewManager.Callbacks {

    companion object {
        private val ARG_SHOP = "x-shop"
        private val ARG_CATEGORY = "x-category"

        fun newInstance(shop: Shop, category: Shop.Category) = ShopCategoryFragment().apply {
            arguments = Bundle().apply {
                putParcelable(ARG_SHOP, shop)
                putParcelable(ARG_CATEGORY, category)
            }
        }
    }

    @Inject lateinit var tagManager: TagManager
    @Inject lateinit var viewModel: ProductListViewModel

    private val disposables = CompositeDisposable()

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
        parentShop = arguments.getParcelable(ARG_SHOP)
        parentCategory = arguments.getParcelable(ARG_CATEGORY)
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        activity.injector.appComponent().inject(this)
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
                                                        filterEnabled = false,
                                                        sortOrderEnabled = false,
                                                        headerEnabled = false, // Do not show Header in shopPage, mocked pagination due to WS create wrong totalCount
                                                        tagManager = tagManager)
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.productList
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { state ->
                    filterData.onNext(state.map { products -> Pair(products.filters, products.totalProductCount) })
                    when {
                        state.loading -> onLoading()
                        state.success -> onSuccess(state.asSuccess().data)
                        state.error -> onError(state.asError().throwable)
                    }
                }
        viewModel.setCategory(parentShop, parentCategory.id)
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
        productListViewManager.setData(totalItemCount = productListResult.totalProductCount,
                                       filterCount = productListResult.filters.size,
                                       selectedFilters = productListResult.filters.toSelectedFilters(),
                                       items = productListResult.products)
    }

    private fun onLoading() {
        productListViewManager.onLoading()
    }

    private fun onError(error: Throwable) {
        productListViewManager.onError(getString(error.toCommonErrorStringRes()))
    }

    override fun onShoppingCartClick(model: ProductCellLayout.Model) {
        dialog = activity.addToShoppingCart(model.product) { quantity ->
            viewModel.addOrUpdateShoppingCart(model.product, quantity)
        }
        tagManager.sendAddToCartFromShop(model.product)
    }

    override fun onShoppingCartQuantityClick(model: ProductCellLayout.Model) {
        delegate!!.showQuantityPicker(model.product)
        tagManager.sendAddToCartFromShop(model.product)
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
