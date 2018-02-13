package com.intermarche.moninter.ui.shared.views.product.filter

import android.support.v4.widget.DrawerLayout
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.addView
import com.intermarche.moninter.utils.unsafeLazy

class FilterDrawerManager(private val drawer: DrawerLayout,
                          private val contentView: ViewGroup,
                          onFiltersSelectionUpdate: (List<UiFilterGroup>) -> Unit) {

    private val searchFilterView by unsafeLazy {
        LayoutInflater.from(contentView.context).inflate(R.layout.search_filter, contentView, false)
    }

    private val viewManager by unsafeLazy {
        SearchFilterViewManager(searchFilterView,
                                {
                                    onFiltersSelectionUpdate(it)
                                    close()
                                })
    }

    private fun open() {
        contentView.removeAllViews()
        contentView.addView(searchFilterView)
        viewManager.reset()
        drawer.openDrawer(Gravity.END)
    }

    fun close(): Unit = drawer.closeDrawer(Gravity.END)

    fun isOpen() = drawer.isDrawerOpen(Gravity.END)

    fun setFilters(filters: List<UiFilterGroup>) {
        if (!isOpen()) open()
        viewManager.filters = filters
    }
}
