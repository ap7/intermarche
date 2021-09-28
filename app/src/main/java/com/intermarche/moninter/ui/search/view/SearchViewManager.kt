package com.intermarche.moninter.ui.search.view

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.widget.SearchView
import androidx.compose.ui.platform.ComposeView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.map
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.ProductListViewManager
import com.intermarche.moninter.ui.shared.views.product.filter.FilterDrawerManager
import com.intermarche.moninter.ui.shared.views.product.filter.SearchFilterViewManager
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.shared.views.product.sort.SortOrderDrawerManager
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.inflateStub
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.subjects.BehaviorSubject


class SearchViewManager(rootView: View,
                        callbacks: ProductListViewManager.Callbacks,
                        private val initalQuery: String = "",
                        private val firstSubmit: Boolean = true,
                        isUserConnected: Boolean,
                        tagContext: TagContext,
                        tagManager: TagManager) {

    private val searchView by rootView.bindView<SearchView>(R.id.search_toolbar_searchview)
    private val shoppingCartView by rootView.bindView<ToolbarShoppingCartSummary>(R.id.toolbar_shopping_cart_summary)
    private val searchTermsView by rootView.bindView<TextView>(R.id.search_terms)
    private val completionLayout by rootView.bindView<ViewGroup>(R.id.search_completion_layout)
    private val searchButton by rootView.bindView<ImageButton>(R.id.search_toggle_button)
    private val recyclerView by rootView.bindView<RecyclerView>(R.id.search_recyclerview)
    private val emptyView by rootView.bindView<View>(R.id.search_emptyview)
    private val headerView by rootView.bindView<View>(R.id.product_list_header)
    private val progressBar by rootView.bindView<ProgressBar>(R.id.search_progressbar)
    private val fabFilter by rootView.bindView<ComposeView>(R.id.fab_filter)

    var isSearchMode = true
    var searchTerms = ""

    val productListViewManager by unsafeLazy {
        ProductListViewManager(recyclerView,
                               emptyView,
                               headerView,
                               progressBar,
                               callbacks,
                               isUserConnected = isUserConnected,
                               tagContext = tagContext,
                               tagManager = tagManager)
    }

    private lateinit var sortOrderDrawerManager: SortOrderDrawerManager

    private lateinit var filterDrawerManager: FilterDrawerManager

    val lastFilledFilterData = BehaviorSubject.create<State<Pair<List<UiFilterGroup>, Int>>>()
    private val filterData = BehaviorSubject.create<State<Pair<List<UiFilterGroup>, Int>>>()

    private val noStoreView by unsafeLazy {
        rootView.inflateStub<ViewGroup>(R.id.search_not_ecommerce_stub).apply {
            findViewById<Button>(R.id.change_store_action).go()
        }
    }

    init {
        searchButton.setOnClickListener { setSearchMode() }
    }

    fun shouldRunSearch(currentTerms: String, forceReload: Boolean) = forceReload || currentTerms != searchTerms
    fun setOnQueryTextListener(onQueryTextListener: SearchView.OnQueryTextListener) {
        searchView.setOnQueryTextListener(onQueryTextListener)
        if (this.initalQuery.isNotEmpty()) {
            searchView.setQuery(initalQuery, firstSubmit)
        } else {
            searchView.requestFocus()
        }
    }

    /* *********************************************
     * Search mode
     * *********************************************/

    fun setSearchMode() {
        isSearchMode = true
        searchView.show()
        searchView.setQuery(searchTerms, false)
        searchTermsView.go()
        shoppingCartView.go()
        searchButton.go()
        completionLayout.show(true)
        fabFilter.go()
    }

    fun updateResultMode(currentTerms: String) {
        isSearchMode = false
        searchTerms = currentTerms
        completionLayout.go()
        searchView.clearFocus()
        searchTermsView.wording = "\"$currentTerms\""
        searchView.go()
        searchTermsView.show()
        shoppingCartView.show()
        searchButton.show()
        if (FeatureFlippingConfig.isFilterButtonEnabled()) {
            fabFilter.show()
        }

    }

    fun clearContent() {
        productListViewManager.clearData()
    }

    fun setQuery(suggestion: String) {
        searchView.setQuery(suggestion, true)
    }

    fun onSaveInstanceState(outState: Bundle) {
        productListViewManager.onSaveInstanceState(outState)
    }

    fun setData(totalItemCount: Int,
                filterCount: Int,
                selectedFilters: List<Query.Filter>,
                items: List<CellProductModel>,
                recalculatedTotalItemCount: Int,
                containsAlcoholBanner : Boolean) {
        productListViewManager.setData(totalItemCount = totalItemCount,
                                       filterCount = filterCount,
                                       selectedFilters = selectedFilters,
                                       items = items,
                                       recalculatedTotalItemCount = recalculatedTotalItemCount,
                                       containsAlcoholBanner = containsAlcoholBanner)
    }

    fun showEmptyStateScan(barCodeText: String) {
        updateResultMode(barCodeText)
        setData(0, 0, emptyList(), emptyList(), 0, false)
    }

    fun onLoading() = productListViewManager.onLoading()

    fun updateCartView(shoppingCartInfo: ToolbarShoppingCartSummary.Model) = shoppingCartView.update(shoppingCartInfo)

    fun setNotEcommerce() {
//        productListViewManager.setNotECommerce()
        noStoreView.show()
        isSearchMode = false
        searchView.go()
        searchButton.go()
        searchTermsView.go()
        shoppingCartView.go()
        completionLayout.hide(false)
    }

    fun onError(message: String) = productListViewManager.onError(message)

    fun onRestoreInstanceState(savedInstanceState: Bundle) = productListViewManager.onRestoreInstanceState(savedInstanceState)

    fun setSortOrderDrawer(sortOrderDrawerManager: SortOrderDrawerManager) {
        this.sortOrderDrawerManager = sortOrderDrawerManager
    }

    fun setFilterDrawer(filterDrawerManager: FilterDrawerManager) {
        this.filterDrawerManager = filterDrawerManager
    }

    fun hideKeyboard() = searchView.hideKeyboard()

    fun isSortDrawerOpen() = sortOrderDrawerManager.isDrawerOpen()

    fun closeSortDrawer() = sortOrderDrawerManager.closeDrawer()

    fun openSortDrawer() = sortOrderDrawerManager.openDrawer()

    fun isFilterDrawerOpen() = filterDrawerManager.isOpen()

    fun closeFilterDrawer() = filterDrawerManager.close()

    fun onFilterClick() = filterDrawerManager.bind(lastFilledFilterData.map { state -> state.map { SearchFilterViewManager.Model(it.first, it.second) } })

    fun publishFilter(state: State<Pair<List<UiFilterGroup>, Int>>) {
        if (state.success) lastFilledFilterData.onNext(state)
        filterData.onNext(state)
    }

    val shouldDisplayResultMode: Boolean
        get() = isSearchMode && searchTerms.isNotBlank()

}
