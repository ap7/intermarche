package com.intermarche.moninter.ui.shared.views.product.filter

import android.support.v4.widget.DrawerLayout
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.Observable

class FilterDrawerManager(private val drawer: DrawerLayout,
                          private val contentView: ViewGroup,
                          onFiltersSelectionUpdate: (List<UiFilterGroup>) -> Unit) {

    private val searchFilterView by unsafeLazy {
        LayoutInflater.from(contentView.context).inflate(R.layout.search_filter, contentView, false)
    }

    private val viewManager by unsafeLazy {
        SearchFilterViewManager(view = searchFilterView,
                                onFiltersSelectionUpdate = {
                                    onFiltersSelectionUpdate(it)
                                },
                                onFinished = {
                                    close()
                                })
    }

    private fun open() {
        contentView.removeAllViews()
        contentView.addView(searchFilterView)
        viewManager.reset()
        drawer.openDrawer(Gravity.END)
    }

    fun close() {
        drawer.closeDrawer(Gravity.END)
        viewManager.clear()
    }

    fun isOpen() = drawer.isDrawerOpen(Gravity.END)

    fun bind(filters: List<UiFilterGroup>, observableProductCount: Observable<State<Int>>) {
        if (!isOpen()) open()
        viewManager.filters = filters
        viewManager.setProductCountObservable(observableProductCount)
    }
}
