package com.intermarche.moninter.ui.shared.views.product

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.retailmedia.DisplayFormat
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.shared.retailmedia.DiptyqueViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.widget.FilterChip
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.convertDpToPixel
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy
import kotlin.properties.Delegates

@Suppress("TooManyFunctions", "LongParameterList")
class ProductListViewManager(
    private val recyclerView: RecyclerView,
    private val emptyView: View,
    headerView: View?,
    private val progressBar: ProgressBar,
    private val callbacks: Callbacks?,
    filterEnabled: Boolean = true,
    private val headerEnabled: Boolean = true,
    private val tagContext: TagContext,
    private val tagManager: TagManager,
    private val isProductReplace: Boolean = false,
    private val isUserConnected: Boolean,
    private val luckyCartClickListener: ProductListAdapter.LuckyCartClickListener?,
    private val isInSearch: Boolean = false
) : ProductListAdapter.ItemCallBacks, RefreshCallbacks, RecyclerView.OnScrollListener() {

    companion object {
        private const val STATE_RECYCLER_VIEW = "ProductListViewManager-recycler.view"
    }

    private val headerViewManager by unsafeLazy {
        if (headerView == null) null else {
            val onFilterDelete: ((filter: Query.Filter) -> Unit)? =
                if (filterEnabled) { filter -> callbacks?.onFilterDelete(filter) } else null
            HeaderViewManager(headerView, onFilterDelete)
        }
    }

    private val productsAdapter by unsafeLazy {
        ProductListAdapter(
            recyclerView.context,
            this,
            isProductReplace,
            isUserConnected,
            tagManager = tagManager,
            object : ProductListAdapter.LuckyCartClickListener {
                override fun onAdClicked(luckyCartAd: LuckyCartAd) {
                    luckyCartClickListener?.onAdClicked(luckyCartAd)
                }
            },
            isInSearch,
            onErrorAction = {
                onRetry(it)
            }
        ).apply {
            recyclerView.adapter = this
        }
    }

    fun setDiptyque(diptyqueViewModel: DiptyqueViewModel?) {
        productsAdapter.setDiptyque(diptyqueViewModel = diptyqueViewModel)
    }

    fun setDisplay(displayFormat: DisplayFormat?) {
        productsAdapter.setDisplay(displayFormat = displayFormat)
    }

    var loading = true
        set(value) {
            if (!fullScrolled) {
                if (value) progressBar.show() else progressBar.hide()
                productsAdapter.setLoader(value, recyclerView = recyclerView)
            }
            field = value
        }

    var fullScrolled by Delegates.observable(false) { _, oldValue, newValue ->
        if (newValue) {
            recyclerView.removeOnScrollListener(endLessScrollListener)
            loading = false
            productsAdapter.setLoader(false, recyclerView)
            progressBar.hide()
        } else {
            if (oldValue) {
                recyclerView.addOnScrollListener(endLessScrollListener)
            }
        }
    }

    var error: Boolean = false

    private val endLessScrollListener = object : RecyclerView.OnScrollListener() {
        override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
            super.onScrolled(recyclerView, dx, dy)
            if (dy > 0 && !error) {
                val visibleItemCount =
                    (recyclerView.layoutManager as LinearLayoutManager).childCount
                val totalItemCount = (recyclerView.layoutManager as LinearLayoutManager).itemCount
                val pastVisibleItems =
                    (recyclerView.layoutManager as LinearLayoutManager).findFirstVisibleItemPosition()
                if (!loading && pastVisibleItems + visibleItemCount >= totalItemCount) {
                    callbacks?.onNextPageRequested()
                    loading = true
                }
            }
        }
    }

    init {
        recyclerView.apply {
            this.itemAnimator = null
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            addItemDecoration(
                DividerItemDecoration(
                    context,
                    DividerItemDecoration.VERTICAL
                )
            )
            addOnScrollListener(endLessScrollListener)
        }
    }

    fun clearData() {
        error = false
        productsAdapter.clear()
        headerViewManager?.hide()
    }

    fun setData(
        selectedFilters: List<Query.Filter>,
        items: List<CellProductModel>,
        containsAlcoholBanner: Boolean,
        shouldResetRecyclerPosition: Boolean = false,
        forceUpdate: Boolean = false
    ) {
        loading = false
        error = false
        val filteredItems = items.toMutableList()
            .filterNot {
                it.product.benefits.firstOrNull()?.let { benefit ->
                    benefit.flashSale?.let { flashSale ->
                        !flashSale.isValid(benefit.expirationDate)
                    } ?: false
                } ?: false
            }
        val lastRecyclerViewState = recyclerView.layoutManager?.onSaveInstanceState()

        productsAdapter.updateData(filteredItems, containsAlcoholBanner, forceUpdate)
        lastRecyclerViewState?.let {
            recyclerView.layoutManager?.onRestoreInstanceState(it)
        }
        if (shouldResetRecyclerPosition) {
            recyclerView.scrollToPosition(0)
        }
        if (items.isEmpty()) {
            headerViewManager?.hide()
            emptyView.show(true)
        } else {
            if (headerEnabled) headerViewManager?.bind(selectedFilters)
            emptyView.go()
        }
    }

    fun setLuckyCartBanner(banner: LuckyCartAd, position: Int, repeatAfter: Int) {
        productsAdapter.setLuckyCartBanner(banner, position, repeatAfter)
    }

    fun onLoading() {
        if (!fullScrolled) progressBar.show()
    }

    fun onError(error: String) {
        loading = false
        this.error = true
        productsAdapter.setError(error, recyclerView = recyclerView)

        recyclerView.smoothScrollToPosition(
            if (productsAdapter.itemCount > 0) {
                productsAdapter.itemCount - 1
            } else 0
        )
        emptyView.go()
    }

    fun onSaveInstanceState(outState: Bundle) {
        recyclerView.layoutManager?.let {
            outState.putParcelable(
                STATE_RECYCLER_VIEW,
                it.onSaveInstanceState()
            )
        }
    }

    fun onRestoreInstanceState(savedInstanceState: Bundle) {
        recyclerView.layoutManager?.onRestoreInstanceState(
            savedInstanceState.getParcelable(
                STATE_RECYCLER_VIEW
            )
        )
    }

    fun clearTimersFlashSale() {
        productsAdapter.clearTimers()
    }

/* ***************** */
/*      Adapter      */
/* ***************** */

    override fun onQuickViewOpen(position: Int, product: Product) {
        recyclerView.postDelayed({ recyclerView.scrollToPosition(position) }, 10)
        callbacks?.onQuickViewOpened(product)
    }

    override fun onQuickViewClose(position: Int) {
        recyclerView.postDelayed({ recyclerView.scrollToPosition(position) }, 10)
    }

    override fun onShoppingCartClick(model: CellProductModel) {
        callbacks?.onShoppingCartClick(model, null)
    }

    override fun onShoppingCartQuantityClick(model: CellProductModel) {
        callbacks?.onShoppingCartQuantityClick(model, null)
    }

    override fun onLoadNext(nextPosition: Int) {
        callbacks?.onNextPageRequested()
    }

    override fun onRetry(nextPosition: Int) {
        productsAdapter.setError(null, recyclerView)
        loading = true
        callbacks?.onRetryRequested()
    }

    override fun onShowDetails(
        productItemViewModel: ProductItemViewModel,
        view: ViewGroup,
        position: Int
    ) {
        tagContext.updateProductProperties(productItemViewModel.cellModel.product, position)
        callbacks?.onShowDetails(productItemViewModel, view)
    }

    override fun onAddToShoppingListClick(product: Product) {
        callbacks?.onAddToFavouriteListClick(product)
    }

    override fun onFlashSaleFinished(productId: String) {
        callbacks?.onFlashSaleFinished(productId)
    }

    override fun onRecommendationClick(product: Product) {
        callbacks?.onRecommendationClick(product)
    }

/* ***************** */
/*     Callbacks     */
/* ***************** */

    interface Callbacks : FavouriteProductsViewModel.ProductRegularListener {
        fun onFilterDelete(filter: Query.Filter)
        fun onNextPageRequested()
        fun onRetryRequested()
        fun onQuickViewOpened(product: Product)
        fun onFlashSaleFinished(productId: String)
    }

/* ***************** */
/*       Header      */
/* ***************** */

    class HeaderViewManager(
        private val view: View,
        private val onFilterDelete: ((filter: Query.Filter) -> Unit)?
    ) {
        private val filterChipsListView by view.bindView<LinearLayout>(
            R.id.product_list_header_filter_chips_list
        )

        fun bind(selectedFilters: List<Query.Filter>) {
            view.show()
            bindFilterChips(selectedFilters = selectedFilters)
        }

        private fun LinearLayout.insertChip(filter: Query.Filter) {
            val layoutParams = this.layoutParams
            (layoutParams as ViewGroup.MarginLayoutParams).marginEnd = context.convertDpToPixel(8)
            addView(filter.toChipView(view, onFilterDelete), layoutParams)
        }

        fun hide() {
            view.go()
        }

        private fun bindFilterChips(selectedFilters: List<Query.Filter>) {
            view.apply {
                if (selectedFilters.isEmpty()) {
                    go()
                } else {
                    show()
                    if (filterChipsListView.childCount > 0) filterChipsListView.removeAllViews()
                    filterChipsListView.apply {
                        selectedFilters.forEach { insertChip(it) }
                    }
                }
            }
        }
    }
}

fun Query.Filter.toChipView(
    view: View,
    onFilterDelete: ((filter: Query.Filter) -> Unit)?
): FilterChip {
    return FilterChip(view.context).apply {
        setText(name)
        setOnDeleteClicked { onFilterDelete?.invoke(this@toChipView) }
    }
}

interface RefreshCallbacks {
    fun onLoadNext(nextPosition: Int)
    fun onRetry(nextPosition: Int)
}
