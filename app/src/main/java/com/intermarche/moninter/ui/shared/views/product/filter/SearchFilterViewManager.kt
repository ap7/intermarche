package com.intermarche.moninter.ui.shared.views.product.filter

import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.support.v7.widget.Toolbar
import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.search.FilterGroup
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.safeSubscribe
import com.intermarche.moninter.ui.shared.views.product.filter.SearchFilterViewManager.Mode
import com.intermarche.moninter.ui.shared.views.product.filter.SearchFilterViewManager.Mode.SEARCH
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.SimpleDelegate
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.blink
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.removeNavigationOnClickListener
import com.intermarche.moninter.utils.removeOnClickListener
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.Observable

class SearchFilterViewManager(private val view: View,
                              private val mode: Mode) {

    private val recyclerView by unsafeLazy {
        view.findViewById<RecyclerView>(R.id.search_filter_list).apply {
            layoutManager = LinearLayoutManager(context)
            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
        }
    }

    private val headerViewManager = HeaderViewManager(view.findViewById(R.id.search_filter_header),
                                                      ::onBack)
    private var filters: List<UiFilterGroup>? = null

    fun observeFilters(observable: Observable<Collection<FilterGroup>>) {
        observable.subscribeOn(ItmSchedulers.mainThread())
                .map { it.arrange(mode).map { filterGroup -> UiFilterGroup(filterGroup) } }
                .safeSubscribe {
                    filters = it
                    showFilterGroupListView()
                }
    }

    private fun onBack() {
        showFilterGroupListView()
    }

    fun reset(): Unit = view.hide()

    private fun showFilterGroupListView() = view.blink {
        headerViewManager.reset()
        FilterGroupListViewManager(headerViewManager,
                                   recyclerView,
                                   filters ?: listOf(),
                                   { filterGroup -> showFilterListView(filterGroup) })
    }

    private fun showFilterListView(filterGroup: UiFilterGroup) = view.blink {
        headerViewManager.reset()
        FilterListViewManager(headerViewManager,
                              recyclerView,
                              filterGroup.name,
                              filterGroup.filters,
                              {})
    }

    enum class Mode {
        SEARCH, CATEGORY
    }
}


/* *************************** */
/*  FilterGroup list creation  */
/* *************************** */

private fun Collection<FilterGroup>.arrange(mode: Mode) = if (mode == SEARCH) {
    arrangeForSearchMode()
} else {
    arrangeForCategoryMode()
}

private fun Collection<FilterGroup>.arrangeForSearchMode() = listOfNotNull(find { it.type == Query.Filter.Type.PROMO },
                                                                           find { it.type == Query.Filter.Type.CRITERIA },
                                                                           find { it.type == Query.Filter.Type.BRAND })

private fun Collection<FilterGroup>.arrangeForCategoryMode() = listOfNotNull(find { it.type == Query.Filter.Type.PROMO },
                                                                             find { it.type == Query.Filter.Type.BRAND },
                                                                             find { it.type == Query.Filter.Type.CATEGORY })


/* ******************** */
/*  Header ViewManager  */
/* ******************** */

class HeaderViewManager(private val toolbar: Toolbar,
                        private val onBack: () -> Unit) {

    init {
        toolbar.navigationIcon
    }

    fun setTitle(title: String) {
        toolbar.title = title
    }

    fun setTitle(title: Int) {
        toolbar.setTitle(title)
    }

    fun enableBack() {
        toolbar.apply {
            setNavigationIcon(R.drawable.ic_arrow_back)
            setNavigationOnClickListener { onBack() }
        }
    }

    fun reset() {
        toolbar.apply {
            title = ""
            navigationIcon = null
            removeNavigationOnClickListener()
        }
    }
}


/* ************************* */
/*  FilterGroup ViewManager  */
/* ************************* */

class FilterGroupListViewManager(private val header: HeaderViewManager,
                                 private val recyclerView: RecyclerView,
                                 private val filterGroups: List<UiFilterGroup>,
                                 private val onFilterGroupSelected: (UiFilterGroup) -> Unit) {
    init {
        header.setTitle(R.string.search_filter_title)
        recyclerView.adapter = ArrayAdapter(SimpleDelegate(R.layout.search_filter_item,
                                                           { view ->
                                                               FilterGroupView(view,
                                                                               { filterGroup -> onFilterGroupSelected(filterGroup) })
                                                           })).apply { setItems(filterGroups) }
    }

    class FilterGroupView(override val view: View,
                          private val onClick: (UiFilterGroup) -> Unit) : ViewHolderDelegate<UiFilterGroup> {
        private val nameView by view.bindView<TextView>(R.id.search_filter_name)

        override fun bindItem(item: UiFilterGroup) {
            nameView.setText(item.name)
            view.setOnClickListener { onClick(item) }
        }

        override fun unbindItem() {
            view.removeOnClickListener()
        }
    }
}


/* ******************** */
/*  Filter ViewManager  */
/* ******************** */

class FilterListViewManager(private val header: HeaderViewManager,
                            private val recyclerView: RecyclerView,
                            private val filterGroupName: Int,
                            private val filters: List<UiFilter>,
                            private val onFilterSelected: (Query.Filter) -> Unit) {
    init {
        header.setTitle(filterGroupName)
        header.enableBack()
        recyclerView.adapter = ArrayAdapter(SimpleDelegate(R.layout.search_filter_item,
                                                           { view -> FilterView(view) })).apply { setItems(filters) }
    }

    class FilterView(override val view: View) : ViewHolderDelegate<UiFilter> {
        private val nameView by view.bindView<TextView>(R.id.search_filter_name)

        override fun bindItem(item: UiFilter) {
            nameView.text = item.name
        }
    }
}





