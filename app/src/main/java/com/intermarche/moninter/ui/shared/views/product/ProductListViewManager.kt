package com.intermarche.moninter.ui.shared.views.product

import android.os.Bundle
import android.support.v7.util.DiffUtil
import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.LinearLayoutManager
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.widget.EmptyRecyclerView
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
                             filterEnabled: Boolean = true,
                             sortOrderEnabled: Boolean = true) : ProductListAdapter.OnItemClickListener {

    companion object {
        private const val STATE_RECYCLER_VIEW = "ProductListViewManager-recycler.view"
    }

    private val headerViewManager by unsafeLazy {
        val onFilterClick: (() -> Unit)? = if (filterEnabled) { -> callbacks.onFilterClick() } else null
        val onSortClick: (() -> Unit)? = if (sortOrderEnabled) { -> callbacks.onSortClick() } else null
        HeaderViewManager(headerView, onFilterClick, onSortClick)
    }
    private val adapter by unsafeLazy { ProductListAdapter(recyclerView.context, this).apply { recyclerView.adapter = this } }

    init {
        recyclerView.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
        }
    }

    fun setTotalItemCount(count: Int) {
        headerViewManager.bind(count)
    }

    fun setData(items: List<ProductCellLayout.Model>) {
        progressBar.hide()
        adapter.updateData(items, DiffUtil.calculateDiff(ProductListAdapter.DiffUtilCallback(adapter.getItems(), items)))
        if (items.isEmpty()) {
            recyclerView.emptyView = emptyView.apply { setText(R.string.search_zero_results) }
        }
    }

    fun onLoading() {
        headerViewManager.hide()
        emptyView.text = ""
        adapter.clear()
        progressBar.show()
    }

    fun onError() {
        progressBar.hide()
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

    override fun onQuickViewOpen(position: Int) {
        recyclerView.postDelayed({ recyclerView.scrollToPosition(position) }, 10)
    }

    override fun onQuickViewClose(position: Int) {
        recyclerView.postDelayed({ recyclerView.scrollToPosition(position) }, 10)
    }

    override fun onShoppingCartClick(model: ProductCellLayout.Model) {
        callbacks.onShoppingCartClick(model)
    }

    override fun onShoppingCartQuantityClick(model: ProductCellLayout.Model) {
        callbacks.onShoppingCartQuantityClick(model)
    }


    /* ***************** */
    /*     Callbacks     */
    /* ***************** */

    interface Callbacks {
        fun onShoppingCartClick(model: ProductCellLayout.Model)
        fun onShoppingCartQuantityClick(model: ProductCellLayout.Model)
        fun onSortClick()
        fun onFilterClick()
    }


    /* ***************** */
    /*       Header      */
    /* ***************** */

    class HeaderViewManager(private val view: View,
                            private val onFilterClick: (() -> Unit)?,
                            private val onSortClick: (() -> Unit)?) {

        private val resultsNbrTextView by view.bindView<TextView>(R.id.product_list_header_results_nbr)
        private val sortOrderTextView by view.bindView<TextView>(R.id.product_list_header_sort_order)

        fun bind(resultsCount: Int) {
            view.show()
            resultsNbrTextView.text = resultsNbrTextView.context.resources.getQuantityString(R.plurals.product_list_header_results_nbr, resultsCount, resultsCount)
            if (resultsCount >= 2) {
                onSortClick?.let { onClick ->
                    sortOrderTextView.apply {
                        show()
                        setOnClickListener { onClick() }
                    }
                }
            } else {
                sortOrderTextView.apply {
                    hide()
                    removeOnClickListener()
                }
            }
        }

        fun hide() {
            view.go()
        }
    }
}