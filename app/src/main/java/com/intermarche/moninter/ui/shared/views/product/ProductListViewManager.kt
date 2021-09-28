package com.intermarche.moninter.ui.shared.views.product

import android.content.Context
import android.graphics.Canvas
import android.graphics.Rect
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.databinding.ObservableBoolean
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.criteo.storetailsdk.view.StoFormatOptionType
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.data.advertisement.Banner
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.filter.toColor
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.ui.widget.FilterChip
import com.intermarche.moninter.ui.widget.PagingRecyclerAdapter
import com.intermarche.moninter.ui.widget.PagingRecyclerAdapter.RefreshCallbacks
import com.intermarche.moninter.ui.widget.UntilLastItemDividerItemDecoration
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.convertDpToPixel
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.removeOnClickListener
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.toCalendar
import com.intermarche.moninter.utils.unsafeLazy

class ProductListViewManager(private val recyclerView: RecyclerView,
                             private val emptyView: View,
                             headerView: View?,
                             private val progressBar: ProgressBar,
                             private val callbacks: Callbacks?,
                             filterEnabled: Boolean = true,
                             sortOrderEnabled: Boolean = true,
                             private val headerEnabled: Boolean = true,
                             private val tagContext: TagContext,
                             private val tagManager: TagManager,
                             private val isProductReplace: Boolean = false,
                             private val isUserConnected: Boolean) : ProductListAdapter.ItemCallBacks, RefreshCallbacks, RecyclerView.OnScrollListener() {

    companion object {
        private const val STATE_RECYCLER_VIEW = "ProductListViewManager-recycler.view"
    }

    val shouldResetRecyclerPosition = ObservableBoolean(false)

    private val headerViewManager by unsafeLazy {
        if (headerView == null) null else {
            val onFilterClick: (() -> Unit)? = if (filterEnabled) { -> callbacks?.onFilterClick() } else null
            val onSortClick: (() -> Unit)? = if (sortOrderEnabled) { -> callbacks?.onSortClick() } else null
            val onFilterDelete: ((filter: Query.Filter) -> Unit)? = if (filterEnabled) { filter -> callbacks?.onFilterDelete(filter) } else null
            HeaderViewManager(headerView, onFilterClick, onSortClick, onFilterDelete)
        }
    }

    private val pagingAdapter by unsafeLazy {
        PagingRecyclerAdapter(adapter = productsAdapter, refreshCallbacks = this).apply { recyclerView.adapter = this }
    }

    private val productsAdapter by unsafeLazy {
        ProductListAdapter(recyclerView.context, this, isProductReplace, isUserConnected, tagManager = tagManager)
    }

    fun addCriteoButterFly(butterFlyModel: ButterFlyModel?) {
        productsAdapter.setButterFly(butterFlyModel)
    }

    init {
        recyclerView.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            addItemDecoration(UntilLastItemDividerItemDecoration(context, DividerItemDecoration.VERTICAL))
        }
    }

    fun clearData() {
        productsAdapter.clear()
        headerViewManager?.hide()
        pagingAdapter.maxItems = 0
    }


    fun setData(totalItemCount: Int,
                filterCount: Int,
                selectedFilters: List<Query.Filter>,
                items: List<CellProductModel>,
                recalculatedTotalItemCount: Int = totalItemCount,
                containsAlcoholBanner: Boolean) {
        progressBar.hide()
        val filteredItems = items.toMutableList()
                .filterNot {
                    it.product.benefits.firstOrNull()?.let { benefit ->
                        benefit.flashSale?.let { flashSale ->
                            !flashSale.isValid(benefit.expirationDate)
                        } ?: false
                    } ?: false
                }
        val attachCriteo = selectedFilters.isEmpty()
        productsAdapter.updateData(filteredItems, attachCriteo, containsAlcoholBanner)
        if (shouldResetRecyclerPosition.get()) {
            recyclerView.scrollToPosition(0)
            shouldResetRecyclerPosition.set(false)
        }
        pagingAdapter.maxItems = recalculatedTotalItemCount

        if (items.isEmpty()) {
            headerViewManager?.hide()
            emptyView.show(true)
        } else {
            if (headerEnabled) headerViewManager?.bind(totalItemCount, filterCount, selectedFilters)
            emptyView.go()
        }
    }

    fun setLuckyCartBanner(banner: Banner, position: Int, repeatAfter: Int) {
        productsAdapter.setLuckyCartBanner(banner, position, repeatAfter)
    }

    fun onLoading() {
        progressBar.show()
    }

    fun onError(error: String) {
        progressBar.hide()
        pagingAdapter.onError(error)
        recyclerView.smoothScrollToPosition(pagingAdapter.itemCount - 1)
        emptyView.go()
    }

    fun onSaveInstanceState(outState: Bundle) {
        recyclerView.layoutManager?.let { outState.putParcelable(STATE_RECYCLER_VIEW, it.onSaveInstanceState()) }
    }

    fun onRestoreInstanceState(savedInstanceState: Bundle) {
        recyclerView.layoutManager?.onRestoreInstanceState(savedInstanceState.getParcelable(STATE_RECYCLER_VIEW))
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
        callbacks?.onShoppingCartClick(model)
    }

    override fun onShoppingCartQuantityClick(model: CellProductModel, stoFormat: StoFormat?) {
        callbacks?.onShoppingCartQuantityClick(model, stoFormat)
    }

    override fun onLoadNext(nextPosition: Int) {
        callbacks?.onNextPageRequested()
    }

    override fun onRetry(nextPosition: Int) {
        callbacks?.onRetryRequested()
    }

    override fun onShowDetails(productItemViewModel: ProductItemViewModel, view: ViewGroup, position: Int, stoFormat: StoFormat?) {
        tagContext.updateProductProperties(productItemViewModel.cellModel.product, position)
        callbacks?.onShowDetails(productItemViewModel, view, stoFormat)
    }

    override fun onAddToShoppingListClick(product: Product) {
        callbacks?.onAddToFavouriteListClick(product)
    }

    override fun onFlashSaleFinished(productId: String) {
        callbacks?.onFlashSaleFinished(productId)
    }

    override fun openRedirectButterFly(stoFormatOptionValue: String, stoFormatOptionType: StoFormatOptionType) {
        callbacks?.openRedirectCriteoButterfly(stoFormatOptionValue, stoFormatOptionType)
    }

    override fun onRecommendationClick(product: Product) {
        callbacks?.onRecommendationClick(product)
    }

    /* ***************** */
    /*     Callbacks     */
    /* ***************** */

    interface Callbacks : FavouriteProductsViewModel.ProductRegularListener {
        fun onSortClick()
        fun onFilterClick()
        fun onFilterDelete(filter: Query.Filter)
        fun onNextPageRequested()
        fun onRetryRequested()
        fun onQuickViewOpened(product: Product)
        fun onFlashSaleFinished(productId: String)
        fun openRedirectCriteoButterfly(stoFormatOptionValue: String, stoFormatOptionType: StoFormatOptionType)
    }


    /* ***************** */
    /*       Header      */
    /* ***************** */

    class HeaderViewManager(private val view: View,
                            private val onFilterClick: (() -> Unit)?,
                            private val onSortClick: (() -> Unit)?,
                            private val onFilterDelete: ((filter: Query.Filter) -> Unit)?) {

        private val countView by view.bindView<TextView>(R.id.product_list_header_count)
        private val sortView by view.bindView<View>(R.id.product_list_header_sort)
        private val filterLabelView by view.bindView<TextView>(R.id.product_list_header_filter_label)
        private val filterCountView by view.bindView<TextView>(R.id.product_list_header_filter_count)
        private val filterChipsView by view.bindView<View>(R.id.product_list_header_filter_chips)
        private val filterChipsListView by view.bindView<LinearLayout>(R.id.product_list_header_filter_chips_list)
        private val separatorView by view.bindView<View>(R.id.product_list_header_separator)
        private val filterContainerView by view.bindView<View>(R.id.filter_container_legacy)

        fun bind(resultsCount: Int,
                 totalFilterCount: Int,
                 selectedFilters: List<Query.Filter>) {
            view.show()
            if (FeatureFlippingConfig.isFilterButtonEnabled()) {
                filterContainerView.go()
                bindFilterChips(selectedFilters = selectedFilters)
            } else {
                countView.wording = countView.context.resources.getQuantityString(R.plurals.product_list_header_results_nbr, resultsCount, resultsCount)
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
                    filterLabelView.apply {
                        show()
                        setOnClickListener { onFilterClick!!() }
                    }
                    filterCountView.apply {
                        if (selectedFilters.isEmpty()) {
                            go()
                        } else {
                            wording = "${selectedFilters.size}"
                            show()
                        }
                        bindFilterChips(selectedFilters)
                    }
                } else {
                    filterLabelView.apply {
                        go()
                        removeOnClickListener()
                    }
                }
                separatorView.apply { if (shouldShowFilterView && shouldShowSortView) show() else go() }
            }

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
            filterChipsView.apply {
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

fun Query.Filter.toChipView(view: View, onFilterDelete: ((filter: Query.Filter) -> Unit)?): FilterChip {
    return FilterChip(view.context).apply {
        setText(name)
        setOnDeleteClicked { onFilterDelete?.invoke(this@toChipView) }
    }
}
