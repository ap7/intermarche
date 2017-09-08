package com.intermarche.moninter.ui.search

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.SearchView
import android.support.v7.widget.SearchView.OnQueryTextListener
import android.support.v7.widget.Toolbar
import android.widget.TextView
import com.google.gson.Gson
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.data.AndroidSharedPreferencesStorage
import com.intermarche.moninter.data.ConcurrentShoppingCart
import com.intermarche.moninter.data.NetworkProductRepository
import com.intermarche.moninter.data.UserPreferences
import com.intermarche.moninter.network.AndroidNetworkInfoService
import com.intermarche.moninter.network.BusinessException
import com.intermarche.moninter.network.HttpApiFactory
import com.intermarche.moninter.network.NetworkUnavailableException
import com.intermarche.moninter.network.ServiceUnavailableException
import com.intermarche.moninter.rx.plusAssign
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.ViewModelHolder
import com.intermarche.moninter.ui.search.ProductCellLayout.Model
import com.intermarche.moninter.ui.search.SearchAdapter.OnItemClickListener
import com.intermarche.moninter.ui.search.SearchListHeaderLayout.OnSortOrderClickListener
import com.intermarche.moninter.ui.search.SearchQuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.ui.widget.EmptyRecyclerView
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.inputMethodManager
import com.intermarche.moninter.utils.intentFor
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import java.util.Locale
import kotlin.LazyThreadSafetyMode.NONE


class SearchActivity : NavigableActivity(R.layout.search_activity), OnItemClickListener, OnDialogInteractionListener {

    companion object {
        private const val EXTRA_DISABLE_ANIMATION = "EXTRA_DISABLE_ANIMATION"
        private const val STATE_RECYCLERVIEW = "STATE_RECYCLERVIEW"
        private const val STATE_ADAPTER = "STATE_ADAPTER"

        fun start(source: Activity, disableAnimation: Boolean = false) {
            val intent = source.intentFor<SearchActivity>().apply {
                putExtra(EXTRA_DISABLE_ANIMATION, disableAnimation)
                if (disableAnimation) addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
                addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            }
            source.startActivity(intent)
            if (disableAnimation) {
                source.overridePendingTransition(0, 0)
            }
        }
    }

    private val viewModel by lazy(NONE) {
        ViewModelHolder.from(this) {
            SearchViewModel(AndroidNetworkInfoService(this),
                            NetworkProductRepository(HttpApiFactory(BuildConfig.PRODUCT_API_BASE_URL).createHttpAPi()),
                            ConcurrentShoppingCart,
                            UserPreferences(AndroidSharedPreferencesStorage(this), Gson()),
                            Locale.getDefault())
        }

    }

    private val disposables = CompositeDisposable()

    private lateinit var sortOrderDrawerManager: SortOrderDrawerManager
    private val searchView by bindView<SearchView>(R.id.search_toolbar_searchview)
    private val shoppingCartView by bindView<TextView>(R.id.search_toolbar_shopping_cart)
    private val emptyView by bindView<TextView>(R.id.search_emptyview)
    private val recyclerView by bindView<EmptyRecyclerView>(R.id.search_recyclerview)
    private val searchListResultHeader by bindView<SearchListHeaderLayout>(R.id.search_result_list_header)
    private val adapter by lazy(NONE) { SearchAdapter(this).apply { setOnItemClickListener(this@SearchActivity) } }

    private val snackbars = arrayListOf<Snackbar>()

    override fun onQuantityItemPicked(quantityItem: QuantityContent.Item, position: Int) {

        recyclerView.findViewHolderForAdapterPosition(position).itemView.apply {
            val model = this.tag as Model
            val cartItem = viewModel.updateShoppingCart(model.product.ean13, quantityItem.units)
            updateProductCell(this as ProductCellLayout, position, model, cartItem?.quantity ?: 0)
        }
    }


    override fun onShoppingCartClick(view: ProductCellLayout, position: Int, model: ProductCellLayout.Model) {
        val item = viewModel.addToShoppingCart(model.product)
        updateProductCell(view, position, model, item.quantity)
    }

    override fun onShoppingCartQuantityClick(view: ProductCellLayout, position: Int, model: ProductCellLayout.Model) {
        SearchQuantityPickerDialog.show(this, position, model.product, viewModel.getShoppingCartItem(model.product.ean13)?.units)
    }

    override fun onQuickViewOpen(position: Int) {
        recyclerView.postDelayed({ recyclerView.scrollToPosition(position) }, 10)
    }

    override fun onQuickViewClose(position: Int) {
        recyclerView.postDelayed({ recyclerView.scrollToPosition(position) }, 10)
    }

    private fun updateProductCell(view: ProductCellLayout, position: Int, model: ProductCellLayout.Model, newQuantity: Int) {
        adapter.setItemAt(position, model.copy(quantity = newQuantity))
        view.quantity = newQuantity
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
                currentFocus?.windowToken?.let { inputMethodManager.hideSoftInputFromWindow(it, 0) }
                searchView.clearFocus()
                viewModel.setSearchQuery(text)
                return true
            }

            override fun onQueryTextChange(text: String): Boolean {
                return true
            }

        })
        sortOrderDrawerManager = SortOrderDrawerManager(findViewById((R.id.navigable_drawer_layout))).apply {
            onSortChangedListener = { viewModel.setSortOrder(it) }
        }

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
                    displaySnackbar(R.string.search_snackbar_no_network, R.string.search_snackbar_cta_ok) { snackbar ->
                        snackbar.dismiss()
                    }
                }

        disposables += viewModel.observeSearchResults()
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe { results ->
                    snackbars.forEach { it.dismiss() }
                    searchListResultHeader.bind(results.size)

                    searchListResultHeader.onSortOrderClickListener = object : OnSortOrderClickListener {
                        override fun onSortOrderClick() {
                            sortOrderDrawerManager.openDrawer()
                        }
                    }
                    adapter.setData(results)
                    if (results.isEmpty()) {
                        recyclerView.emptyView = emptyView.apply { setText(R.string.search_zero_results) }
                    }
                }

        disposables += viewModel.observeErrors().subscribe { error ->
            val message = when (error) {
                is NetworkUnavailableException, is ServiceUnavailableException -> R.string.search_error_service_unavailable
                is BusinessException -> R.string.search_error_business
                else -> R.string.search_error_unexpected
            }
            displaySnackbar(message, R.string.search_snackbar_cta_retry) { snackbar ->
                snackbar.dismiss()
                viewModel.retrySearch()
            }
        }

        disposables += viewModel.observeShoppingCart().subscribe { (price, count) ->
            shoppingCartView.text = getString(R.string.shopping_cart_price_format, price, count)
        }
    }

    override fun onPause() {
        super.onPause()
        disposables.clear()
        if (intent.getBooleanExtra(EXTRA_DISABLE_ANIMATION, false)) {
            overridePendingTransition(0, 0)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putParcelable(STATE_RECYCLERVIEW, recyclerView.layoutManager.onSaveInstanceState())
        outState.putParcelable(STATE_ADAPTER, adapter.onSaveInstanceState())
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        adapter.onRestoreInstanceState(savedInstanceState.getParcelable(STATE_ADAPTER))
        recyclerView.layoutManager.onRestoreInstanceState(savedInstanceState.getParcelable(STATE_RECYCLERVIEW))
    }

    fun displaySnackbar(messageResId: Int, actionResId: Int, action: (Snackbar) -> Unit) {
        snackbars += Snackbar.make(findViewById(R.id.search_rootview), messageResId, Snackbar.LENGTH_INDEFINITE).apply {
            setAction(actionResId) { action(this) }
            setActionTextColor(getColorCompat(R.color.white))
        }.apply { show() }
    }

}

