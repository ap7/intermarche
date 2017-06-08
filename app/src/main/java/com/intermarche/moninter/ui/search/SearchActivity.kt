package com.intermarche.moninter.ui.search

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.SearchView
import android.support.v7.widget.SearchView.OnQueryTextListener
import android.support.v7.widget.Toolbar
import android.widget.TextView
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.data.ConcurrentShoppingCart
import com.intermarche.moninter.data.NetworkProductRepository
import com.intermarche.moninter.data.Product
import com.intermarche.moninter.network.AndroidNetworkInfoService
import com.intermarche.moninter.network.BusinessException
import com.intermarche.moninter.network.HttpApiFactory
import com.intermarche.moninter.network.NetworkUnavailableException
import com.intermarche.moninter.network.ServiceUnavailableException
import com.intermarche.moninter.ui.search.ProductCellLayout.ShoppingCartClickListener
import com.intermarche.moninter.ui.widget.EmptyRecyclerView
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.inputMethodManager
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.plusAssign
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers
import java.util.Locale
import kotlin.LazyThreadSafetyMode.NONE


class SearchActivity : BaseActivity(R.layout.search_activity), ShoppingCartClickListener {
    companion object {
        private const val EXTRA_DISABLE_ANIMATION = "EXTRA_DISABLE_ANIMATION"

        fun start(source: Activity, pos: Int, disableAnimation: Boolean = false) {
            val intent = source.intentFor<SearchActivity>().apply {
                putExtra(EXTRA_DISABLE_ANIMATION, disableAnimation)
                putExtra(EXTRA_POS, pos)
                if (disableAnimation) addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
            }
            source.startActivity(intent)
            if (disableAnimation) {
                source.overridePendingTransition(0, 0)
            }
        }
    }

    private val viewModel by lazy(NONE) {
        SearchViewModel(AndroidNetworkInfoService(this),
                        NetworkProductRepository(HttpApiFactory(BuildConfig.PRODUCT_API_BASE_URL).createHttpAPi()),
                        ConcurrentShoppingCart,
                        Locale.getDefault())
    }
    private val disposables = CompositeDisposable()

    private val searchView by bindView<SearchView>(R.id.search_toolbar_searchview)
    private val shoppingCartView by bindView<TextView>(R.id.search_toolbar_shopping_cart)
    private val emptyView by bindView<TextView>(R.id.search_emptyview)
    private val recyclerView by bindView<EmptyRecyclerView>(R.id.search_recyclerview)
    private val adapter by lazy(NONE) { SearchAdapter(this).apply { shoppingCartItemClickListener = this@SearchActivity } }

    private val snackbars = arrayListOf<Snackbar>()

    override fun onAddToShoppingCartClick(view: ProductCellLayout, product: Product) {
        val item = viewModel.addToShoppingCart(product)
        view.quantity = item.quantity
    }

    override fun onRemoveFromShoppingCartClick(view: ProductCellLayout, ean13: String) {
        val item = viewModel.removeFromShoppingCart(ean13)
        view.quantity = item?.quantity ?: 0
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
        }

        searchView.setOnQueryTextListener(object : OnQueryTextListener {
            override fun onQueryTextSubmit(text: String): Boolean {
                inputMethodManager.hideSoftInputFromWindow(currentFocus.windowToken, 0)
                viewModel.setSearchQuery(pos, text)
                return true
            }

            override fun onQueryTextChange(text: String): Boolean {
                return true
            }

        })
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
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe { results ->
                    snackbars.forEach { it.dismiss() }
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
                viewModel.retrySearch()
                snackbar.dismiss()
            }
        }

        disposables += viewModel.observeShoppingCart().subscribe { (price, count) ->
            shoppingCartView.text = "$price ($count)"
        }
    }

    override fun onPause() {
        super.onPause()
        disposables.clear()
        if (intent.getBooleanExtra(EXTRA_DISABLE_ANIMATION, false)) {
            overridePendingTransition(0, 0)
        }
    }

    fun displaySnackbar(messageResId: Int, actionResId: Int, action: (Snackbar) -> Unit) {
        snackbars += Snackbar.make(findViewById(R.id.search_rootview), messageResId, Snackbar.LENGTH_INDEFINITE).apply {
            setAction(actionResId) { action(this) }
            setActionTextColor(getColorCompat(R.color.white))
        }.apply { show() }
    }

}

