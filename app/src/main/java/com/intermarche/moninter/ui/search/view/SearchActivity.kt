package com.intermarche.moninter.ui.search.view

import android.app.Activity
import android.content.Intent
import android.databinding.DataBindingUtil
import android.os.Bundle
import android.os.Parcelable
import android.support.design.widget.Snackbar
import android.support.v7.app.AlertDialog
import android.support.v7.widget.SearchView
import android.support.v7.widget.SearchView.OnQueryTextListener
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.product.toSelectedFilters
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.databinding.SearchActivityBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.Filter
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.map
import com.intermarche.moninter.ui.product.details.ProductDetailsActivity
import com.intermarche.moninter.ui.search.ProductSearchAutocompleteViewModel
import com.intermarche.moninter.ui.search.ProductSearchAutocompleteViewModel.Listener
import com.intermarche.moninter.ui.search.ProductSearchAutocompleteViewModelFactory
import com.intermarche.moninter.ui.search.SearchViewModel
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.ProductListViewManager
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.shared.views.product.filter.FilterDrawerManager
import com.intermarche.moninter.ui.shared.views.product.filter.SearchFilterViewManager
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.shared.views.product.sort.SortOrderDrawerManager
import com.intermarche.moninter.ui.splash.view.SplashScreenActivity
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.addView
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.inputMethodManager
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.showKeyboard
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.subjects.BehaviorSubject
import kotlinx.android.parcel.Parcelize
import kotlinx.android.synthetic.main.search_activity.*
import timber.log.Timber
import javax.inject.Inject


class SearchActivity : NavigableActivity(R.layout.search_activity, Type.SHELVES,
                                         useNavigableCoordinatorLayout = false),
        ProductListViewManager.Callbacks, OnDialogInteractionListener, Listener {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<SearchActivity>()

        fun createIntent(source: Activity, options: DeepLinkOptions): Intent {
            return createIntent(source).apply {
                putExtra(PARAM_SEARCH_DEEP_LINK_OPTIONS, options)
            }
        }

        private const val PARAM_SEARCH_DEEP_LINK_OPTIONS = "PARAM_SEARCH_DEEP_LINK_OPTIONS"

        const val ARG_IS_SEARCH_MODE = "ARG_IS_SEARCH_MODE"
        const val ARG_CURRENT_TERMS = "ARG_CURRENT_TERMS"
    }

    @Parcelize
    data class DeepLinkOptions(val keyword: String, val filters: List<Int>) : Parcelable

    @Inject override lateinit var tagManager: TagManager
    @Inject lateinit var viewModel: SearchViewModel
    @Inject lateinit var autocompleteViewModelFactory: ProductSearchAutocompleteViewModelFactory
    private lateinit var autocompleteViewModel: ProductSearchAutocompleteViewModel
    private lateinit var bindings: SearchActivityBinding

    private val disposables = CompositeDisposable()

    private val filterData = BehaviorSubject.create<State<Pair<List<UiFilterGroup>, Int>>>()

    private lateinit var sortOrderDrawerManager: SortOrderDrawerManager
    private val searchView by bindView<SearchView>(R.id.search_toolbar_searchview)
    private val shoppingCartView by bindView<ToolbarShoppingCartSummary>(R.id.toolbar_shopping_cart_summary)
    private val searchButton by bindView<ImageButton>(R.id.search_toggle_button)
    private val searchTermsView by bindView<TextView>(R.id.search_terms)
    private val completionLayout by bindView<ViewGroup>(R.id.search_completion_layout)

    private val filterDrawerManager by unsafeLazy {
        FilterDrawerManager(drawerLayout,
                            navigationDrawerContentView,
                            onFiltersSelectionUpdate = { viewModel.setFilters(it) },
                            onFilterClosed = ::onFilterClosed)
    }

    private val snackbars = arrayListOf<Snackbar>()

    private val productListViewManager by unsafeLazy {
        ProductListViewManager(search_recyclerview,
                               search_emptyview,
                               product_list_header,
                               search_progressbar,
                               this)
    }
    private var dialog: AlertDialog? = null

    private var isSearchMode = true
    private var searchTerms = ""

    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        autocompleteViewModel = getViewModel { autocompleteViewModelFactory.supply() }
        bindings = DataBindingUtil.bind(search_activity)
        bindings.autocomplete = autocompleteViewModel

        searchView.setOnQueryTextListener(object : OnQueryTextListener {
            override fun onQueryTextSubmit(text: String): Boolean {
                tagManager.sendProductSearch()
                setResultsMode(text)
                return true
            }

            override fun onQueryTextChange(text: String): Boolean {
                autocompleteViewModel.terms = text
                return true
            }
        })

        navigationDrawerContentView.addView(R.layout.search_sort)
        sortOrderDrawerManager = SortOrderDrawerManager(drawerLayout, navigationDrawerContentView).apply {
            onSortChangedListener = {
                viewModel.setSort(it)
            }
        }

        searchButton.setOnClickListener { setSearchMode() }

        setUpDisplayMode(savedInstanceState)
    }

    private fun setUpDisplayMode(savedInstanceState: Bundle?) {

        if (savedInstanceState != null &&
                !savedInstanceState.getBoolean(ARG_IS_SEARCH_MODE, true)) {
            isSearchMode = false
            searchTerms = savedInstanceState.getString(ARG_CURRENT_TERMS)
            setResultsMode(searchTerms)
        } else {
            val options = intent.extras?.getParcelable<DeepLinkOptions>(PARAM_SEARCH_DEEP_LINK_OPTIONS)
            options?.let { setDeepLinkedMode(it) } ?: setSearchMode()
        }

    }

    private fun setDeepLinkedMode(options: DeepLinkOptions) {
        if (options.filters.isEmpty()) {
            setResultsMode(options.keyword)
        } else {
            disposables += viewModel.observeFiltersForQuery(options.keyword, options.filters)
                    .observeOn(ItmSchedulers.mainThread())
                    .subscribe({ filters ->
                                   setResultsMode(options.keyword, filters)
                               },
                               { startActivity(intentFor<SplashScreenActivity>()) })
        }
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.observeNetworkInfo()
                .filter { !it.isConnected }
                .subscribe {
                    snackbars += displaySnackbar(view = contentView,
                                                 messageResId = R.string.search_snackbar_no_network,
                                                 actionResId = R.string.search_snackbar_cta_ok,
                                                 duration = Snackbar.LENGTH_INDEFINITE) { snackbar ->
                        snackbar.dismiss()
                    }
                }

        disposables += viewModel.searchResults
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { state ->
                    snackbars.forEach { it.dismiss() }
                    filterData.onNext(state.map { products -> Pair(products.filters, products.totalProductCount) })

                    when {
                        state.success -> state.asSuccess().data.let { productList ->
                            val selectedFilters = productList.filters.toSelectedFilters()
                            tagFilters(selectedFilters)
                            productListViewManager.setData(totalItemCount = productList.totalProductCount,
                                                           filterCount = productList.filters.size,
                                                           selectedFilters = selectedFilters,
                                                           items = productList.products)
                        }
                        state.error -> state.asError().throwable.let { error -> productListViewManager.onError(getString(error.toCommonErrorStringRes())) }
                        state.loading -> productListViewManager.onLoading()
                    }
                }

        disposables += viewModel.observeShoppingCart()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ shoppingCartInfos -> shoppingCartView.update(shoppingCartInfos) },
                           { error -> Timber.w(error) })

        autocompleteViewModel.listener = this
    }

    private fun tagFilters(selectedFilters: List<Filter>) {
        val usedFilters = selectedFilters.toSet()
        tagManager.sendFilterTypesUsage(usedFilters)
    }

    override fun onPause() {
        disposables.clear()
        dialog?.dismiss()
        dialog = null
        searchView.hideKeyboard()
        autocompleteViewModel.listener = null
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        productListViewManager.onSaveInstanceState(outState)
        outState.putBoolean(ARG_IS_SEARCH_MODE, isSearchMode)
        outState.putString(ARG_CURRENT_TERMS, searchTerms)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        productListViewManager.onRestoreInstanceState(savedInstanceState)
    }

    override fun onBackPressed() {
        if (sortOrderDrawerManager.isDrawerOpen()) sortOrderDrawerManager.closeDrawer()
        else if (filterDrawerManager.isOpen()) filterDrawerManager.close()
        else if (isSearchMode && searchTerms.isNotBlank()) setResultsMode(searchTerms, forceReload = false)
        else super.onBackPressed()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    /* *********************************************
     * Autocomplete listeners
     * *********************************************/
    override fun onSuggestionChosen(suggestion: String) {
        searchView.setQuery(suggestion, true)
    }

    /* *********************************************
     * Search mode
     * *********************************************/

    private fun setSearchMode() {
        searchView.show()
        searchView.requestFocus()
        searchView.post { searchView.showKeyboard() }
        searchTermsView.go()
        shoppingCartView.go()
        searchButton.go()
        isSearchMode = true
        completionLayout.show(true)
    }

    /* *********************************************
     * Results mode
     * *********************************************/

    private fun setResultsMode(currentTerms: String,
                               filters: List<Query.Filter>? = null,
                               forceReload: Boolean = true) {
        if (forceReload || currentTerms != searchTerms) {
            productListViewManager.clearData()
            viewModel.setSearchQuery(currentTerms, filters)
        }
        isSearchMode = false
        searchTerms = currentTerms

        updateResultsModeUi(currentTerms)
    }

    private fun updateResultsModeUi(currentTerms: String) {
        completionLayout.go()
        currentFocus?.windowToken?.let { inputMethodManager.hideSoftInputFromWindow(it, 0) }
        searchView.clearFocus()
        searchTermsView.text = "\"$currentTerms\""
        searchView.go()
        searchTermsView.show()
        shoppingCartView.show()
        searchButton.show()
    }

    /* ***************** */
    /*  Quantity Picker  */
    /* ***************** */

    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int) {
        viewModel.addOrUpdateShoppingCart(product, newQuantity)
    }

    private fun showQuantityPicker(product: Product) {
        QuantityPickerDialog.show(this, product, viewModel.getShoppingCartItem(product.ean13)?.quantityIncrementCount)
    }


    /* ***************** */
    /*    View Manager   */
    /* ***************** */

    override fun onShoppingCartClick(model: ProductCellLayout.Model) {
        dialog = addToShoppingCart(model.product) { quantity ->
            viewModel.addOrUpdateShoppingCart(model.product, quantity)
        }
        tagManager.sendAddToCartFromSearch(model.product)
    }

    override fun onShoppingCartQuantityClick(model: ProductCellLayout.Model) {
        showQuantityPicker(model.product)
        tagManager.sendUsedQuantityPicker()
        tagManager.sendAddToCartFromSearch(model.product)
    }

    override fun onQuickViewOpened(product: Product) {
        tagManager.sendQuickViewOpenedFromSearch(product)
    }

    override fun onSortClick() {
        sortOrderDrawerManager.openDrawer()
    }

    override fun onFilterClick() {
        filterDrawerManager.bind(filterData.map { state -> state.map { SearchFilterViewManager.Model(it.first, it.second) } })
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
        val activityOptions = ProductDetailsActivity.makeTransitionAnimations(this, view, toolbar!!)
        this.window.applyDefaultTransitions()
        startActivity(ProductDetailsActivity.createIntent(this, product), activityOptions.toBundle())
    }

    private fun onFilterClosed() = tagManager.sendFilterButtonPressed()

}