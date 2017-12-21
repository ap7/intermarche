package com.intermarche.moninter.ui.shared.views.product.filter

import android.support.v4.widget.DrawerLayout
import android.view.Gravity
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.unsafeLazy

class FilterDrawerManager(private val drawer: DrawerLayout,
                          onFiltersSelectionUpdate: (List<UiFilterGroup>) -> Unit) {

    private val viewManager by unsafeLazy {
        SearchFilterViewManager(drawer.findViewById(R.id.search_filter),
                                {
                                    onFiltersSelectionUpdate(it)
                                    close()
                                })
    }

    private fun open() {
        drawer.openDrawer(Gravity.END)
        viewManager.reset()
    }

    fun close(): Unit = drawer.closeDrawer(Gravity.END)

    fun isOpen() = drawer.isDrawerOpen(Gravity.END)

    fun setFilters(filters: List<UiFilterGroup>) {
        if (!isOpen()) open()
        viewManager.filters = filters
    }
}
