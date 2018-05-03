package com.intermarche.moninter.ui.shared.views.product

import android.os.Bundle
import android.support.v7.util.DiffUtil
import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.LinearLayoutManager
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendQuickViewOpened
import com.intermarche.moninter.tools.analytics.sendUsedQuantityPicker
import com.intermarche.moninter.ui.widget.EmptyRecyclerView
import com.intermarche.moninter.ui.widget.PagingRecyclerAdapter
import com.intermarche.moninter.ui.widget.PagingRecyclerAdapter.RefreshCallbacks
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.removeOnClickListener
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy

class ProductListViewManager(private val recyclerView: EmptyRecyclerView,
                             private val emptyView: TextView,
                             headerView: View,
                             private val progressBar: ProgressBar,
                             private val callbacks: Callbacks,
                             private val tagManager: TagManager,
                             filterEnabled: Boolean = true,
                             sortOrderEnabled: Boolean = true) : ProductListAdapter.OnItemClickListener, RefreshCallbacks {

    companion object {
        private const val STATE_RECYCLER_VIEW = "ProductListViewManager-recycler.view"
    }

    private val headerViewManager by unsafeLazy {
        val onFilterClick: (() -> Unit)? = if (filterEnabled) { -> callbacks.onFilterClick() } else null
        val onSortClick: (() -> Unit)? = if (sortOrderEnabled) { -> callbacks.onSortClick() } else null
        HeaderViewManager(headerView, onFilterClick, onSortClick)
    }

    private val pagingAdapter by unsafeLazy {
        PagingRecyclerAdapter(adapter = productsAdapter, refreshCallbacks = this).apply { recyclerView.adapter = this }
    }

    private val productsAdapter by unsafeLazy {
        ProductListAdapter(recyclerView.context, this)
    }

    init {
        recyclerView.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
        }
    }

    fun setData(totalItemCount: Int,
                filterCount: Int,
                selectedFilterCount: Int,
                items: List<ProductCellLayout.Model>) {
        progressBar.hide()
        productsAdapter.updateData(items, DiffUtil.calculateDiff(ProductListAdapter.DiffUtilCallback(productsAdapter.getItems(), items)))
        pagingAdapter.maxItems = totalItemCount
        if (items.isEmpty()) {
            recyclerView.emptyView = emptyView.apply { setText(R.string.search_zero_results) }
        }
        headerViewManager.bind(totalItemCount, filterCount, selectedFilterCount)
    }

    fun onLoading() {
        headerViewManager.hide()
        emptyView.text = ""
        pagingAdapter.maxItems = 0
        productsAdapter.clear()
        progressBar.show()
    }

    fun onError(error: String) {
        progressBar.hide()
        pagingAdapter.onError(error)
    }

    fun onSaveInstanceState(outState: Bundle) {
        outState.putParcelable(STATE_RECYCLER_VIEW, recyclerView.layoutManager.onSaveInstanceState())
    }

    fun onRestoreInstanceState(savedInstanceState: Bundle) {
        recyclerView.layoutManager.onRestoreInstanceState(savedInstanceState.getParcelable(STATE_RECYCLER_VIEW))
    }


    /* ***************** */
    /*      Adapter      */
    /* ***************** */

    override fun onQuickViewOpen(position: Int, product: Product) {
        recyclerView.postDelayed({ recyclerView.scrollToPosition(position) }, 10)
        tagManager.sendQuickViewOpened(product)
    }

    override fun onQuickViewClose(position: Int) {
        recyclerView.postDelayed({ recyclerView.scrollToPosition(position) }, 10)
    }

    override fun onShoppingCartClick(model: ProductCellLayout.Model) {
        callbacks.onShoppingCartClick(model)
    }

    override fun onShoppingCartQuantityClick(model: ProductCellLayout.Model) {
        callbacks.onShoppingCartQuantityClick(model)
        tagManager.sendUsedQuantityPicker()
    }

    override fun onLoadNext(nextPosition: Int) {
        callbacks.onNextPageRequested()
    }

    override fun onRetry(nextPosition: Int) {
        callbacks.onRetryRequested()
    }

    /* ***************** */
    /*     Callbacks     */
    /* ***************** */

    interface Callbacks {
        fun onShoppingCartClick(model: ProductCellLayout.Model)
        fun onShoppingCartQuantityClick(model: ProductCellLayout.Model)
        fun onSortClick()
        fun onFilterClick()
        fun onNextPageRequested()
        fun onRetryRequested()
    }


    /* ***************** */
    /*       Header      */
    /* ***************** */

    class HeaderViewManager(private val view: View,
                            private val onFilterClick: (() -> Unit)?,
                            private val onSortClick: (() -> Unit)?) {

        private val countView by view.bindView<TextView>(R.id.product_list_header_count)
        private val sortView by view.bindView<View>(R.id.product_list_header_sort)
        private val filterView by view.bindView<View>(R.id.product_list_header_filter)
        private val filterCountView by view.bindView<TextView>(R.id.product_list_header_filter_count)
        private val separatorView by view.bindView<View>(R.id.product_list_header_separator)

        fun bind(resultsCount: Int,
                 totalFilterCount: Int,
                 selectedFilterCount: Int) {
            view.show()
            countView.text = countView.context.resources.getQuantityString(R.plurals.product_list_header_results_nbr, resultsCount, resultsCount)
            val shouldShowSortView = resultsCount >= 2 && onSortClick != null
            val shouldShowFilterView = totalFilterCount > 0 && onFilterClick != null
            if (shouldShowSortView) {
                sortView.apply {
                    show()
                    setOnClickListener { onSortClick!!() }
                }
            } else {
                sortView.apply {
                    go()
                    removeOnClickListener()
                }
            }
            if (shouldShowFilterView) {
                filterView.apply {
                    show()
                    setOnClickListener { onFilterClick!!() }
                }
                filterCountView.apply {
                    if (selectedFilterCount == 0) {
                        go()
                    } else {
                        text = "$selectedFilterCount"
                        show()
                    }
                }
            } else {
                filterView.apply {
                    go()
                    removeOnClickListener()
                }
            }
            separatorView.apply { if (shouldShowFilterView && shouldShowSortView) show() else go() }
        }

        fun hide() {
            view.go()
        }
    }
}
