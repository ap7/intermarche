package com.intermarche.moninter.ui.search.view

import android.app.Activity
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.support.v7.widget.SearchView
import android.support.v7.widget.SearchView.OnQueryTextListener
import com.intermarche.moninter.R
import com.intermarche.moninter.data.network.BusinessException
import com.intermarche.moninter.data.network.NetworkUnavailableException
import com.intermarche.moninter.data.network.ServiceUnavailableException
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.search.SearchViewModel
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.ProductListViewManager
import com.intermarche.moninter.ui.shared.views.product.sort.SortOrderDrawerManager
import com.intermarche.moninter.utils.addView
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.inputMethodManager
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import javax.inject.Inject


class SearchActivity : NavigableActivity(R.layout.search_activity, Type.SHELVES, useNavigableCoordinatorLayout = false), ProductListViewManager.Callbacks, OnDialogInteractionListener {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<SearchActivity>()
    }

    @Inject lateinit var viewModel: SearchViewModel

    private val disposables = CompositeDisposable()

    private lateinit var sortOrderDrawerManager: SortOrderDrawerManager
    private val searchView by bindView<SearchView>(R.id.search_toolbar_searchview)
    private val shoppingCartView by bindView<ToolbarShoppingCartSummary>(R.id.toolbar_shopping_cart_summary)

    private val snackbars = arrayListOf<Snackbar>()

    private lateinit var productListViewManager: ProductListViewManager


    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        productListViewManager = ProductListViewManager(findViewById(R.id.search_recyclerview),
                                                        findViewById(R.id.search_emptyview),
                                                        findViewById(R.id.product_list_header),
                                                        findViewById(R.id.search_progressbar),
                                                        this,
                                                        filterEnabled = false)

        searchView.setOnQueryTextListener(object : OnQueryTextListener {
            override fun onQueryTextSubmit(text: String): Boolean {
                currentFocus?.windowToken?.let { inputMethodManager.hideSoftInputFromWindow(it, 0) }
                searchView.clearFocus()
                productListViewManager.onLoading()
                viewModel.setSearchQuery(text)
                return true
            }

            override fun onQueryTextChange(text: String): Boolean {
                return true
            }
        })

        navigationDrawerContentView.addView(R.layout.search_sort)
        sortOrderDrawerManager = SortOrderDrawerManager(drawerLayout).apply {
            onSortChangedListener = {
                productListViewManager.onLoading()
                viewModel.setSort(it)
            }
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

        disposables += viewModel.observeSearchResults()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { (results, totalCount, _) ->
                    snackbars.forEach { it.dismiss() }
                    productListViewManager.setData(totalItemCount = totalCount,
                                                   filterCount = 0,
                                                   items = results)
                }

        disposables += viewModel.observeErrors()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { error ->
                    Timber.w(error)
                    val message = when (error) {
                        is NetworkUnavailableException, is ServiceUnavailableException -> R.string.error_service_unavailable
                        is BusinessException -> R.string.search_error_business
                        else -> R.string.error_unexpected
                    }
                    productListViewManager.onError(getString(message))

                    displaySnackbar(view = contentView,
                                    messageResId = message,
                                    actionResId = R.string.search_snackbar_cta_retry,
                                    duration = Snackbar.LENGTH_INDEFINITE) { snackbar ->
                        snackbar.dismiss()
                        viewModel.retrySearch()
                        productListViewManager.onLoading()
                    }
                }

        disposables += viewModel.observeShoppingCart()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread()).subscribe { (price, count) ->
            shoppingCartView.update(price, count)
        }
    }

    override fun onPause() {
        disposables.clear()
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        productListViewManager.onSaveInstanceState(outState)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        productListViewManager.onRestoreInstanceState(savedInstanceState)
    }

    override fun onBackPressed() {
        if (sortOrderDrawerManager.isDrawerOpen()) sortOrderDrawerManager.closeDrawer()
        else super.onBackPressed()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }


    /* ***************** */
    /*  Quantity Picker  */
    /* ***************** */

    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int) {
        viewModel.addOrUpdateShoppingCart(product, newQuantity)
    }

    private fun showQuantityPicker(product: Product) {
        QuantityPickerDialog.show(this, product, viewModel.getShoppingCartItem(product.ean13)?.units)

    }


    /* ***************** */
    /*    View Manager   */
    /* ***************** */

    override fun onShoppingCartClick(model: ProductCellLayout.Model) {
        viewModel.addOrUpdateShoppingCart(model.product, 1)
    }

    override fun onShoppingCartQuantityClick(model: ProductCellLayout.Model) {
        showQuantityPicker(model.product)
    }

    override fun onSortClick() {
        sortOrderDrawerManager.openDrawer()
    }

    override fun onFilterClick() {
        // TODO Not implemented yet
    }

    override fun onNextPageRequested() {
        viewModel.nextPage()
    }

    override fun onRetryRequested() {
        viewModel.retrySearch()
    }
}

