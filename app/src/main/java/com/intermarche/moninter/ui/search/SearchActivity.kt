package com.intermarche.moninter.ui.search

import android.app.Activity
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.support.v7.util.DiffUtil
import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.SearchView
import android.support.v7.widget.SearchView.OnQueryTextListener
import android.support.v7.widget.Toolbar
import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.data.network.BusinessException
import com.intermarche.moninter.data.network.NetworkUnavailableException
import com.intermarche.moninter.data.network.ServiceUnavailableException
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.search.SearchAdapter.DiffUtilCallback
import com.intermarche.moninter.ui.search.SearchAdapter.OnItemClickListener
import com.intermarche.moninter.ui.search.SearchListHeaderLayout.OnSortOrderClickListener
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.widget.EmptyRecyclerView
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.inputMethodManager
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import me.zhanghai.android.materialprogressbar.MaterialProgressBar
import javax.inject.Inject


class SearchActivity : NavigableActivity(R.layout.search_activity, Type.SHELVES), OnItemClickListener, OnDialogInteractionListener {

    companion object {
        private const val STATE_RECYCLERVIEW = "STATE_RECYCLERVIEW"

        fun createIntent(source: Activity) = source.intentFor<SearchActivity>()
    }

    @Inject lateinit var viewModel: SearchViewModel

    private val disposables = CompositeDisposable()

    private lateinit var sortOrderDrawerManager: SortOrderDrawerManager
    private val searchView by bindView<SearchView>(R.id.search_toolbar_searchview)
    private val searchProgressBar by bindView<MaterialProgressBar>(R.id.product_search_progressbar2)
    private val shoppingCartView by bindView<ToolbarShoppingCartSummary>(R.id.toolbar_shopping_cart_summary)
    private val emptyView by bindView<TextView>(R.id.search_emptyview)
    private val recyclerView by bindView<EmptyRecyclerView>(R.id.search_recyclerview)
    private val searchListResultHeader by bindView<SearchListHeaderLayout>(R.id.search_result_list_header)
    private val adapter by unsafeLazy { SearchAdapter(this).apply { setOnItemClickListener(this@SearchActivity) } }

    private val snackbars = arrayListOf<Snackbar>()


    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int) {
        viewModel.addOrUpdateShoppingCart(product, newQuantity)
    }

    override fun onShoppingCartClick(view: ProductCellLayout, position: Int, model: ProductCellLayout.Model) {
        viewModel.addOrUpdateShoppingCart(model.product, 1)
    }

    override fun onShoppingCartQuantityClick(view: ProductCellLayout, position: Int, model: ProductCellLayout.Model) {
        QuantityPickerDialog.show(this, model.product, viewModel.getShoppingCartItem(model.product.ean13)?.units)
    }

    override fun onQuickViewOpen(position: Int) {
        recyclerView.postDelayed({ recyclerView.scrollToPosition(position) }, 10)
    }

    override fun onQuickViewClose(position: Int) {
        recyclerView.postDelayed({ recyclerView.scrollToPosition(position) }, 10)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        val searchToolbar by bindView<Toolbar>(R.id.search_toolbar)
        setSupportActionBar(searchToolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        recyclerView.apply {
            adapter = this@SearchActivity.adapter
            layoutManager = LinearLayoutManager(this@SearchActivity, LinearLayoutManager.VERTICAL, false)
            addItemDecoration(DividerItemDecoration(this@SearchActivity, DividerItemDecoration.VERTICAL))
        }

        searchView.setOnQueryTextListener(object : OnQueryTextListener {
            override fun onQueryTextSubmit(text: String): Boolean {
                searchProgressBar.visibility = View.VISIBLE
                currentFocus?.windowToken?.let { inputMethodManager.hideSoftInputFromWindow(it, 0) }
                searchView.clearFocus()
                clearRecyclerView()
                viewModel.setSearchQuery(text)
                return true
            }

            override fun onQueryTextChange(text: String): Boolean {
                return true
            }

        })
        sortOrderDrawerManager = SortOrderDrawerManager(findViewById(R.id.navigable_drawer_layout)).apply {
            onSortChangedListener = {
                searchProgressBar.visibility = View.VISIBLE
                clearRecyclerView()
                viewModel.setSortOrder(it)
            }
        }

    }

    private fun clearRecyclerView() {
        emptyView.text = ""
        adapter.clear()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.observeNetworkInfo()
                .filter { !it.isConnected }
                .subscribe {
                    snackbars += displaySnackbar(view = viewContainer,
                                                 messageResId = R.string.search_snackbar_no_network,
                                                 actionResId = R.string.search_snackbar_cta_ok,
                                                 duration = Snackbar.LENGTH_INDEFINITE) { snackbar ->
                        snackbar.dismiss()
                    }
                }

        disposables += viewModel.observeSearchResults()
                .map { it to DiffUtil.calculateDiff(DiffUtilCallback(adapter.getItems(), it)) }
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { (results, diff) ->
                    snackbars.forEach { it.dismiss() }
                    searchListResultHeader.bind(results.size)

                    searchListResultHeader.onSortOrderClickListener = object : OnSortOrderClickListener {
                        override fun onSortOrderClick() {
                            sortOrderDrawerManager.openDrawer()
                        }
                    }
                    adapter.updateData(results, diff)
                    if (results.isEmpty()) {
                        recyclerView.emptyView = emptyView.apply { setText(R.string.search_zero_results) }
                    }
                    searchProgressBar.visibility = View.INVISIBLE
                }

        disposables += viewModel.observeErrors()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { error ->
                    searchProgressBar.visibility = View.INVISIBLE
                    val message = when (error) {
                        is NetworkUnavailableException, is ServiceUnavailableException -> R.string.error_service_unavailable
                        is BusinessException -> R.string.search_error_business
                        else -> R.string.error_unexpected
                    }

                    displaySnackbar(view = viewContainer,
                                    messageResId = message,
                                    actionResId = R.string.search_snackbar_cta_retry,
                                    duration = Snackbar.LENGTH_INDEFINITE) { snackbar ->
                        snackbar.dismiss()
                        viewModel.retrySearch()
                        searchProgressBar.visibility = View.VISIBLE
                    }
                }

        disposables += viewModel.observeShoppingCart().observeOn(ItmSchedulers.mainThread()).subscribe { (price, count) ->
            shoppingCartView.update(price, count)
        }
    }

    override fun onPause() {
        super.onPause()
        disposables.clear()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putParcelable(STATE_RECYCLERVIEW, recyclerView.layoutManager.onSaveInstanceState())
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        recyclerView.layoutManager.onRestoreInstanceState(savedInstanceState.getParcelable(STATE_RECYCLERVIEW))
    }
}

