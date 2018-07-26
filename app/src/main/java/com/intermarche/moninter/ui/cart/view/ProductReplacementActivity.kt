package com.intermarche.moninter.ui.cart.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.support.v7.widget.RecyclerView
import android.view.View
import android.widget.Button
import com.intermarche.moninter.R
import com.intermarche.moninter.R.id
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.core.product.toSelectedFilters
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.Filter
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendFilterButtonPressed
import com.intermarche.moninter.tools.analytics.sendFilterTypesUsage
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.map
import com.intermarche.moninter.ui.product.families.ProductListViewModel
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.ProductListViewManager
import com.intermarche.moninter.ui.shared.views.product.filter.FilterDrawerManager
import com.intermarche.moninter.ui.shared.views.product.filter.SearchFilterViewManager
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.shared.views.product.sort.SortOrderDrawerManager
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.subjects.BehaviorSubject
import kotlinx.android.synthetic.main.product_replacement_activity.*
import javax.inject.Inject

class ProductReplacementActivity : BaseActivity(R.layout.product_replacement_activity), ProductListViewManager.Callbacks, QuantityPickerDialog.OnDialogInteractionListener {

    companion object {
        private const val ARG_REPLACED_PRODUCT = "x-replaced_product"
        const val ARG_NEW_PRODUCT = "x-new-product"

        fun createIntent(source: Activity, product: Product): Intent {
            return source.intentFor<ProductReplacementActivity>().apply {
                putExtra(ARG_REPLACED_PRODUCT, product)
            }
        }
    }

    @Inject lateinit var tagManager: TagManager
    @Inject lateinit var viewModel: ProductListViewModel

    private val disposables = CompositeDisposable()

    private val filterData = BehaviorSubject.create<State<Pair<List<UiFilterGroup>, Int>>>()

    private lateinit var replacedProduct: Product

    private val recyclerView by bindView<RecyclerView>(R.id.product_list_recyclerview)
    private val showShelfCta by bindView<Button>(R.id.product_replacement_see_shelf)
    private val noReplacementCta by bindView<Button>(R.id.product_replacement_no_replace)

    private lateinit var productListViewManager: ProductListViewManager
    private val filterManager by unsafeLazy {
        FilterDrawerManager(navigable_drawer_layout, product_replacement_drawer, ::applyFilters, ::onFilterClosed)
    }

    private val sortManager by unsafeLazy {
        SortOrderDrawerManager(navigable_drawer_layout, product_replacement_drawer).apply {
            onSortChangedListener = ::applySort
        }
    }

    private var dialog: AlertDialog? = null


    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        replacedProduct = intent.getParcelableExtra(ARG_REPLACED_PRODUCT)

        productListViewManager = ProductListViewManager(recyclerView,
                                                        findViewById(id.product_list_emptyview),
                                                        findViewById(id.product_list_header),
                                                        findViewById(id.product_list_progressbar),
                                                        this,
                                                        tagManager).apply { onLoading() }

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        showShelfCta.setOnClickListener { switchToShelfMode() }
        noReplacementCta.setOnClickListener { doNotReplace() }
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.productList
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { state ->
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
                        state.error -> state.asError().throwable.let { error -> productListViewManager.onError(getString(error.toCommonErrorStringRes())) }
                    }
                }
        viewModel.setCategory(replacedProduct.familyId)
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
        QuantityPickerDialog.show(this, model.product, model.quantity)
    }

    override fun onShoppingCartQuantityClick(model: ProductCellLayout.Model) {
        QuantityPickerDialog.show(this, model.product, model.quantity)
    }

    /* *********************************************
     * Quantity picker callbacks
     * *********************************************/
    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int) {
        if (newQuantity == oldQuantity) return

        viewModel.addOrUpdateShoppingCart(product, newQuantity)
        viewModel.addOrUpdateShoppingCart(replacedProduct, 0)
        setResult(Activity.RESULT_OK, Intent().apply {
            putExtra(ARG_NEW_PRODUCT, product)
        })
        finish()
    }

    private fun doNotReplace() {
        viewModel.addOrUpdateShoppingCart(replacedProduct, 0)
        finish()
    }

    private fun switchToShelfMode() {
        viewModel.setCategory(replacedProduct.shelveId)
        showShelfCta.visibility = View.GONE
    }


    /* ***************** */
    /*       Filters     */
    /* ***************** */

    override fun onSortClick() {
        sortManager.openDrawer()
    }

    override fun onFilterClick() {
        filterManager.bind(filterData.map { state -> state.map { SearchFilterViewManager.Model(it.first, it.second) } })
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
        // No. Do not go to details.
    }

    private fun onFilterClosed() = tagManager.sendFilterButtonPressed()

    /* ***************** */
    /*      Filters      */
    /* ***************** */

    private fun applyFilters(filters: List<UiFilterGroup>) {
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

    private fun applySort(sort: Sort) {
        productListViewManager.onLoading()
        viewModel.setSort(sort)
    }


}
