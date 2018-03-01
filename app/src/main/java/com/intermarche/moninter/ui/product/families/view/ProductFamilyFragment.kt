package com.intermarche.moninter.ui.product.families.view

import android.content.Context
import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v7.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.data.network.BusinessException
import com.intermarche.moninter.data.network.NetworkUnavailableException
import com.intermarche.moninter.data.network.ServiceNotFoundException
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.map
import com.intermarche.moninter.ui.product.families.ProductListResult
import com.intermarche.moninter.ui.product.families.ProductListViewModel
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.ProductListViewManager
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.widget.EmptyRecyclerView
import com.intermarche.moninter.utils.injector
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import javax.inject.Inject

class ProductFamilyFragment : Fragment(), ProductListViewManager.Callbacks {

    companion object {
        private val ARG_CATEGORY = "x-category"

        fun newInstance(category: ProductCategory) = ProductFamilyFragment().apply {
            arguments = Bundle().apply { putParcelable(ARG_CATEGORY, category) }
        }
    }

    @Inject lateinit var viewModel: ProductListViewModel

    private val disposables = CompositeDisposable()

    private var filters = listOf<UiFilterGroup>()

    private lateinit var parentCategory: ProductCategory

    private lateinit var recyclerView: EmptyRecyclerView
    private lateinit var productListViewManager: ProductListViewManager
    private var delegate: Delegate? = null
    private var dialog: AlertDialog? = null


    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
        return inflater.inflate(R.layout.product_families_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        recyclerView = view.findViewById(R.id.product_list_recyclerview)
        productListViewManager = ProductListViewManager(recyclerView,
                                                        view.findViewById(R.id.product_list_emptyview),
                                                        view.findViewById(R.id.product_list_header),
                                                        view.findViewById(R.id.product_list_progressbar),
                                                        this).apply { onLoading() }
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.observeProductList(parentCategory)
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { (results, filters, totalCount) ->
                    this.filters = filters
                    productListViewManager.setData(totalItemCount = totalCount,
                                                   filterCount = filters.size,
                                                   items = results)
                }

        disposables += viewModel.observeErrors()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { error ->
                    Timber.w(error)
                    val message = when (error) {
                        is NetworkUnavailableException, is ServiceNotFoundException -> R.string.error_service_unavailable
                        is BusinessException -> R.string.search_error_business
                        else -> R.string.error_unexpected
                    }
                    productListViewManager.onError(getString(message))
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

    override fun onShoppingCartClick(model: ProductCellLayout.Model) {
        dialog = activity.addToShoppingCart(model.product) { quantity ->
            viewModel.addOrUpdateShoppingCart(model.product, quantity)
        }
    }

    override fun onShoppingCartQuantityClick(model: ProductCellLayout.Model) {
        delegate!!.showQuantityPicker(model.product)
    }

    override fun onSortClick() {
        delegate!!.showSort()
    }

    override fun onFilterClick() {
        val productCountObservable = viewModel.observeProductSearchLifecycle().toProductCountObservable()
        delegate!!.showFilters(filters, productCountObservable)
    }

    private fun Observable<State<ProductListResult>>.toProductCountObservable(): Observable<State<Int>> =
            map { state -> state.map { productList -> productList.totalProductCount } }

    override fun onNextPageRequested() {
        viewModel.nextPage()
    }

    override fun onRetryRequested() {
        viewModel.retrySearch()
    }

    /* ***************** */
    /*      Filters      */
    /* ***************** */

    fun applyFilters(filters: List<UiFilterGroup>) {
        productListViewManager.onLoading()
        viewModel.setFilters(filters)
    }

    /* *********************************************
     * Sort
     * *********************************************/

    fun applySort(sort: Sort) {
        productListViewManager.onLoading()
        viewModel.setSort(sort)
    }

    /* ***************** */
    /*      Delegate     */
    /* ***************** */

    interface Delegate {
        fun showQuantityPicker(product: Product)
        fun showFilters(filters: List<UiFilterGroup>, productCountObservable: Observable<State<Int>>)
        fun showSort()
    }

}
