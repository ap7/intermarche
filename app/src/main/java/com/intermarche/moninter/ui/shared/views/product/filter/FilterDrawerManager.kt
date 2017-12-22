package com.intermarche.moninter.ui.shared.views.product.filter

import android.support.v4.widget.DrawerLayout
import android.view.Gravity
import com.intermarche.moninter.R
import io.reactivex.Observable

class FilterDrawerManager(private val drawer: DrawerLayout) {

    private val viewManager by lazy { SearchFilterViewManager(drawer.findViewById(R.id.search_filter), Mode.CATEGORY) }

    fun open() {
        drawer.openDrawer(Gravity.END)
        viewManager.reset()
    }

    fun close(): Unit = drawer.closeDrawer(Gravity.END)

    fun isOpen() = drawer.isDrawerOpen(Gravity.END)

    fun setFilters(filters: Observable<List<UiFilterGroup>>): Unit = viewManager.observeFilters(filters)
}
