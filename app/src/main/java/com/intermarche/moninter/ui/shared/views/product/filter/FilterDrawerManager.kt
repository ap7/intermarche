package com.intermarche.moninter.ui.shared.views.product.filter

import android.support.v4.widget.DrawerLayout
import android.view.Gravity
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.search.FilterGroup
import io.reactivex.Observable

class FilterDrawerManager(private val drawer: DrawerLayout) {

    private val viewManager by lazy { SearchFilterViewManager(drawer.findViewById(R.id.search_filter), SearchFilterViewManager.Mode.CATEGORY) }

    fun open() {
        drawer.openDrawer(Gravity.END)
        viewManager.reset()
    }

    fun close(): Unit = drawer.closeDrawer(Gravity.END)

    fun isOpen() = drawer.isDrawerOpen(Gravity.END)

    fun setFilters(filters: Observable<Collection<FilterGroup>>): Unit = viewManager.observeFilters(filters)
}
