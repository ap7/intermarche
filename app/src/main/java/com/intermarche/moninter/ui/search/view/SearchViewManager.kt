package com.intermarche.moninter.ui.search.view

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.INTERACTION_BUTTON_SEE_ALL_RESULT_SEARCH
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.ProductListAdapter
import com.intermarche.moninter.ui.shared.views.product.ProductListViewManager
import com.intermarche.moninter.ui.shared.views.product.filter.FabMiddleScreenButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.inflateStub
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@SuppressLint("ClickableViewAccessibility")
@SuppressWarnings("TooManyFunctions", "LongParameterList")
class SearchViewManager(
    rootView: View,
    callbacks: ProductListViewManager.Callbacks,
    initalQuery: String = "",
    isUserConnected: Boolean,
    private val tagManager: TagManager,
    private val coroutineScope: CoroutineScope,
    luckyCartClickListener: ProductListAdapter.LuckyCartClickListener?,
    private val lifecycle: Lifecycle,
    private val listener: (CellProductActions, CellProductModel) -> Unit,
) {

    private val completionLayout by rootView.bindView<RecyclerView>(R.id.search_completion_layout)
    private val recyclerView by rootView.bindView<RecyclerView>(R.id.search_recyclerview)
    private val emptyView by rootView.bindView<View>(R.id.search_emptyview)
    private val headerView by rootView.bindView<View>(R.id.product_list_header)
    private val progressBar by rootView.bindView<ProgressBar>(R.id.search_progressbar)
    private val fabFilter by rootView.bindView<ComposeView>(R.id.fab_filter)
    private val fabAllResult by rootView.bindView<ComposeView>(R.id.fab_all_result)

    private val _searchUiState =
        MutableStateFlow(SearchToolBarUiState(currentSearchInput = initalQuery))
    val searchUiState: StateFlow<SearchToolBarUiState> = _searchUiState

    private val _searchActionFlow: MutableSharedFlow<SearchEvent> = MutableSharedFlow()
    val searchActionFlow: SharedFlow<SearchEvent> = _searchActionFlow

    val productListViewManager by unsafeLazy {
        ProductListViewManager(
            recyclerView = recyclerView,
            emptyView = emptyView,
            headerView = headerView,
            progressBar = progressBar,
            callbacks = callbacks,
            tagManager = tagManager,
            isUserConnected = isUserConnected,
            luckyCartClickListener = luckyCartClickListener,
            isInSearch = true,
            listener = listener,
            lifecycle = lifecycle,
        )
    }

    private val noStoreView by unsafeLazy {
        rootView.inflateStub<ViewGroup>(R.id.search_not_ecommerce_stub).apply {
            findViewById<Button>(R.id.change_store_action).go()
        }
    }

    val shouldDisplayResultMode: Boolean
        get() = _searchUiState.value.run {
            isSearchMode && searchTerms.isNotBlank()
        }

    init {
        completionLayout.setOnTouchListener { _, _ ->
            completionLayout.hideKeyboard()
            false
        }
        observeEvents()
    }

    private fun handleTextInputChange(inputText: String) {
        _searchUiState.update { it.copy(currentSearchInput = inputText) }
        if (inputText.isBlank()) {
            fabAllResult.go()
        } else {
            if (!fabAllResult.hasComposition) {
                fabAllResult.setContent {
                    FabMiddleScreenButton(
                        onClick = {
                            val currentQuery = _searchUiState.value.currentSearchInput
                            if (currentQuery.isNotBlank()) {
                                tagManager.tagEvent(
                                    appellant = INTERACTION_BUTTON_SEE_ALL_RESULT_SEARCH,
                                    eventLabel = inputText,
                                )
                                setQuery(currentQuery)
                            }
                        },
                        label = LocalContext.current.getString(R.string.see_all_products_fab_cta),
                        icon = null,
                    )
                }
            }
            fabAllResult.show()
        }
    }

    private fun observeEvents() {
        coroutineScope.launch {
            searchActionFlow.onEach {
                when (it) {
                    is SearchInputChangeEvent -> handleTextInputChange(it.text)
                    is SubmitSearchEvent -> Unit
                }
            }.launchIn(coroutineScope)
        }
    }

    fun shouldRunSearch(currentTerms: String, forceReload: Boolean) =
        forceReload || currentTerms != _searchUiState.value.searchTerms

    /* *********************************************
     * Search mode
     * *********************************************/

    fun setSearchMode() {
        _searchUiState.update { it.copy(isSearchMode = true) }
        completionLayout.show(true)
        fabFilter.go()
    }

    fun updateResultMode(currentTerms: String) {
        _searchUiState.update {
            it.copy(isSearchMode = false, searchTerms = currentTerms, isEcommerceAvailable = true)
        }
        completionLayout.go()
        fabFilter.show()
        fabAllResult.go(true)
    }

    fun clearContent() {
        productListViewManager.clearData()
    }

    fun setQuery(suggestion: String) {
        coroutineScope.launch {
            _searchActionFlow.emit(SubmitSearchEvent(query = suggestion))
        }
    }

    fun onSaveInstanceState(outState: Bundle) {
        productListViewManager.onSaveInstanceState(outState)
    }

    fun setData(
        selectedFilters: List<Query.Filter>,
        items: List<CellProductModel>,
        containsAlcoholBanner: Boolean,
        shouldResetRecyclerViewPosition: Boolean = false,
        forceUpdate: Boolean = false,
    ) {
        productListViewManager.setData(
            selectedFilters = selectedFilters,
            items = items,
            containsAlcoholBanner = containsAlcoholBanner,
            shouldResetRecyclerViewPosition,
            forceUpdate = forceUpdate,
        )
    }

    fun showEmptyStateScan(barCodeText: String) {
        updateResultMode(barCodeText)
        setData(emptyList(), emptyList(), false)
    }

    fun onLoading() = productListViewManager.onLoading()

    fun onQueryTextChanged(inputText: String) {
        coroutineScope.launch {
            _searchActionFlow.emit(SearchInputChangeEvent(text = inputText))
        }
    }

    fun setNotEcommerce() {
        noStoreView.show()
        _searchUiState.update { it.copy(isSearchMode = false, isEcommerceAvailable = false) }
        completionLayout.hide(false)
        fabFilter.go(true)
    }

    fun onError(message: String) = productListViewManager.onError(message)

    fun onRestoreInstanceState(savedInstanceState: Bundle) =
        productListViewManager.onRestoreInstanceState(savedInstanceState)

    fun updateSearchState(searchMode: Boolean, query: String) {
        _searchUiState.update { it.copy(isSearchMode = searchMode, searchTerms = query) }
    }
}

data class SearchToolBarUiState(
    val isSearchMode: Boolean = true,
    val isEcommerceAvailable: Boolean = true,
    val searchTerms: String = "",
    val requestFocus: Boolean = true,
    val currentSearchInput: String = "",
)

sealed class SearchEvent
data class SubmitSearchEvent(val query: String) : SearchEvent()
data class SearchInputChangeEvent(val text: String) : SearchEvent()
