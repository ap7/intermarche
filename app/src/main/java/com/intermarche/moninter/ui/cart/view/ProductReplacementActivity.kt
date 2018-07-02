package com.intermarche.moninter.ui.cart.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.support.v7.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.id
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.core.product.toSelectedFilters
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.Filter
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendAddToCartFromUniverses
import com.intermarche.moninter.tools.analytics.sendFilterTypesUsage
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.map
import com.intermarche.moninter.ui.product.families.ProductListViewModel
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.ProductListViewManager
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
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

class ProductReplacementActivity : BaseActivity(R.layout.product_replacement_activity), ProductListViewManager.Callbacks {

    companion object {
        private const val ARG_FAMILY_CATEGORY = "x-family-category"
        private const val ARG_UNIVERSE_CATEGORY = "x-universe-category"
        private const val ARG_SHELF_CATEGORY = "x-shelf-category"

        fun createIntent(source: Activity, category: ProductCategory, shelf: ProductCategory, universe: ProductCategory): Intent {
            return source.intentFor<ProductReplacementActivity>().apply {
                putExtra(ARG_FAMILY_CATEGORY, category)
                putExtra(ARG_SHELF_CATEGORY, shelf)
                putExtra(ARG_UNIVERSE_CATEGORY, universe)
            }
        }
    }

    @Inject lateinit var tagManager: TagManager
    @Inject lateinit var viewModel: ProductListViewModel

    private val disposables = CompositeDisposable()

    private val filterData = BehaviorSubject.create<State<Pair<List<UiFilterGroup>, Int>>>()

    private lateinit var family: ProductCategory
    private lateinit var shelf: ProductCategory
    private lateinit var universe: ProductCategory

    private val recyclerView by bindView<RecyclerView>(R.id.product_list_recyclerview)

    private lateinit var productListViewManager: ProductListViewManager
    private val filterManager by unsafeLazy {
        FilterDrawerManager(navigable_drawer_layout, product_replacement_drawer, ::applyFilters)
    }

    private val sortManager = SortOrderDrawerManager(navigable_drawer_layout, product_replacement_drawer).apply {
        onSortChangedListener = ::applySort
    }

    private var dialog: AlertDialog? = null


    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        family = intent.getParcelableExtra(ARG_FAMILY_CATEGORY)
        shelf = intent.getParcelableExtra(ARG_SHELF_CATEGORY)
        universe = intent.getParcelableExtra(ARG_UNIVERSE_CATEGORY)

        productListViewManager = ProductListViewManager(recyclerView,
                                                        findViewById(id.product_list_emptyview),
                                                        findViewById(id.product_list_header),
                                                        findViewById(id.product_list_progressbar),
                                                        this,
                                                        tagManager).apply { onLoading() }

        actionBar?.setDisplayHomeAsUpEnabled(true)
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
        viewModel.setCategory(family)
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
        dialog = addToShoppingCart(model.product) { quantity ->
            viewModel.addOrUpdateShoppingCart(model.product, quantity)
        }
        tagManager.sendAddToCartFromUniverses(product = model.product,
                                              familyName = family.name,
                                              shelfName = shelf.name,
                                              universeName = universe.name
        )
    }

    override fun onShoppingCartQuantityClick(model: ProductCellLayout.Model) {
        viewModel.addOrUpdateShoppingCart(model.product, model.quantity)
        tagManager.sendAddToCartFromUniverses(product = model.product,
                                              familyName = family.name,
                                              shelfName = shelf.name,
                                              universeName = universe.name
        )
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

    /* ***************** */
    /*      Filters      */
    /* ***************** */

    fun applyFilters(filters: List<UiFilterGroup>) {
        productListViewManager.onLoading()
        viewModel.setFilters(filters)
    }

    private fun tagSelectedFilters(selectedFilters: List<Filter>) {
        val filterTypes = selectedFilters.map { it.type }.toSet()
        tagManager.sendFilterTypesUsage(filterTypes)
    }


    /* *********************************************
     * Sort
     * *********************************************/

    fun applySort(sort: Sort) {
        productListViewManager.onLoading()
        viewModel.setSort(sort)
    }


}
