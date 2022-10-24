package com.intermarche.moninter.ui.search.view

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.widget.SearchView
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.ProductListAdapter
import com.intermarche.moninter.ui.shared.views.product.ProductListViewManager
import com.intermarche.moninter.ui.shared.views.product.filter.FabMiddleScreenButton
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.inflateStub
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy

@SuppressLint("ClickableViewAccessibility")
@Suppress("TooManyFunctions")
class SearchViewManager(
    rootView: View,
    callbacks: ProductListViewManager.Callbacks,
    private val initalQuery: String = "",
    private val firstSubmit: Boolean = true,
    isUserConnected: Boolean,
    private val tagManager: TagManager,
    luckyCartClickListener: ProductListAdapter.LuckyCartClickListener?,
    private val listener: (CellProductActions, CellProductModel) -> Unit
) {

    private val searchView by rootView.bindView<SearchView>(R.id.search_toolbar_searchview)
    private val shoppingCartView by rootView.bindView<ToolbarShoppingCartSummary>(
        R.id.toolbar_shopping_cart_summary
    )
    private val searchTermsView by rootView.bindView<TextView>(R.id.search_terms)
    private val completionLayout by rootView.bindView<RecyclerView>(R.id.search_completion_layout)
    private val searchButton by rootView.bindView<ImageButton>(R.id.search_toggle_button)
    private val recyclerView by rootView.bindView<RecyclerView>(R.id.search_recyclerview)
    private val emptyView by rootView.bindView<View>(R.id.search_emptyview)
    private val headerView by rootView.bindView<View>(R.id.product_list_header)
    private val progressBar by rootView.bindView<ProgressBar>(R.id.search_progressbar)
    private val fabFilter by rootView.bindView<ComposeView>(R.id.fab_filter)
    private val fabAllResult by rootView.bindView<ComposeView>(R.id.fab_all_result)

    var isSearchMode = true
    var searchTerms = ""

    val productListViewManager by unsafeLazy {
        ProductListViewManager(
            recyclerView,
            emptyView,
            headerView,
            progressBar,
            callbacks,
            tagManager = tagManager,
            isUserConnected = isUserConnected,
            luckyCartClickListener = luckyCartClickListener,
            isInSearch = true,
            listener = listener
        )
    }

    private val noStoreView by unsafeLazy {
        rootView.inflateStub<ViewGroup>(R.id.search_not_ecommerce_stub).apply {
            findViewById<Button>(R.id.change_store_action).go()
        }
    }

    init {
        searchButton.setOnClickListener { setSearchMode() }
        completionLayout.setOnTouchListener { _, _ ->
            searchView.clearFocus()
            false
        }
    }

    fun shouldRunSearch(currentTerms: String, forceReload: Boolean) =
        forceReload || currentTerms != searchTerms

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
        fabFilter.show()
        fabAllResult.go(true)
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

    fun setData(
        selectedFilters: List<Query.Filter>,
        items: List<CellProductModel>,
        containsAlcoholBanner: Boolean,
        shouldResetRecyclerViewPosition: Boolean = false,
        forceUpdate: Boolean = false
    ) {
        productListViewManager.setData(
            selectedFilters = selectedFilters,
            items = items,
            containsAlcoholBanner = containsAlcoholBanner,
            shouldResetRecyclerViewPosition,
            forceUpdate = forceUpdate
        )
    }

    fun showEmptyStateScan(barCodeText: String) {
        updateResultMode(barCodeText)
        setData(emptyList(), emptyList(), false)
    }

    fun onLoading() = productListViewManager.onLoading()

    fun updateCartView(shoppingCartInfo: ToolbarShoppingCartSummary.Model) =
        shoppingCartView.update(shoppingCartInfo)

    fun onQueryTextChanged(query: String) {
        if (query.isBlank()) {
            fabAllResult.go()
        } else {
            if (!fabAllResult.hasComposition) {
                fabAllResult.setContent {
                    FabMiddleScreenButton(
                        onClick = {
                            val currentQuery = searchView.query.toString()
                            if (currentQuery.isNotBlank()) {
                                tagManager.tagEvent(
                                    appellant = TagContext.INTERACTION_BUTTON_SEE_ALL_RESULT_SEARCH,
                                    eventLabel = query
                                )
                                setQuery(searchView.query.toString())
                            }
                        },
                        label = LocalContext.current.getString(R.string.see_all_products_fab_cta),
                        icon = null
                    )
                }
            }
            fabAllResult.show()
        }
    }

    fun setNotEcommerce() {
        // productListViewManager.setNotECommerce()
        noStoreView.show()
        isSearchMode = false
        searchView.go()
        searchButton.go()
        searchTermsView.go()
        shoppingCartView.go()
        completionLayout.hide(false)
        fabFilter.go(true)
    }

    fun onError(message: String) = productListViewManager.onError(message)

    fun onRestoreInstanceState(savedInstanceState: Bundle) =
        productListViewManager.onRestoreInstanceState(savedInstanceState)

    fun hideKeyboard() = searchView.hideKeyboard()

    val shouldDisplayResultMode: Boolean
        get() = isSearchMode && searchTerms.isNotBlank()
}
