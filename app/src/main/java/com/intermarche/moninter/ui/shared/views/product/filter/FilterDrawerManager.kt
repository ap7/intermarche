package com.intermarche.moninter.ui.shared.views.product.filter

import android.support.v4.widget.DrawerLayout
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable

class FilterDrawerManager(private val drawer: DrawerLayout,
                          private val contentView: ViewGroup,
                          onFiltersSelectionUpdate: (List<UiFilterGroup>) -> Unit) {

    private val disposable = CompositeDisposable()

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
        disposable.clear()
    }

    fun isOpen() = drawer.isDrawerOpen(Gravity.END)

    fun bind(data: Observable<State<SearchFilterViewManager.Model>>) {
        if (!isOpen()) open()
        disposable.apply {
            clear()
            this += data.observeOn(ItmSchedulers.mainThread())
                    .subscribe { viewManager.bindData(it) }
        }
    }
}
