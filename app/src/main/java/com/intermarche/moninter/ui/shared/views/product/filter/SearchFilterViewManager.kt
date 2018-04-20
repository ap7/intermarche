package com.intermarche.moninter.ui.shared.views.product.filter

import android.support.annotation.StringRes
import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.support.v7.widget.Toolbar
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.TextAppearanceSpan
import android.view.MenuItem.SHOW_AS_ACTION_ALWAYS
import android.view.View
import android.widget.CheckBox
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.R.style
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.SimpleDelegate
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.blink
import com.intermarche.moninter.utils.findById
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.removeNavigationOnClickListener
import com.intermarche.moninter.utils.removeOnClickListener
import com.intermarche.moninter.utils.setQuantityText
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable

class SearchFilterViewManager(private val view: View,
                              private val onFiltersSelectionUpdate: (List<UiFilterGroup>) -> Unit,
                              private val onFinished: () -> Unit) {

    private val compositeDisposable = CompositeDisposable()

    private val recyclerView by unsafeLazy {
        view.findViewById<RecyclerView>(R.id.search_filter_list).apply {
            layoutManager = LinearLayoutManager(context)
            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
        }
    }
    private val headerViewManager = HeaderViewManager(view.findViewById(R.id.search_filter_header),
                                                      ::onBack)
    private val applyButton = view.findById<LoadingButton>(R.id.search_filter_submit).apply {
        setOnClickListener { onFinished() }
    }

    fun setProductCountObservable(observableProductCount: Observable<State<Int>>) {
        compositeDisposable.clear()
        compositeDisposable += observableProductCount
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(::updateApplyButtonStatus)
    }

    private fun updateApplyButtonStatus(state: State<Int>) {
        applyButton.apply {
            setLoading(state.loading)
            when {
                state.error -> setText(R.string.search_filter_apply)
                state.success -> state.asSuccess().data.let {
                    setQuantityText(
                            resId = R.plurals.search_filter_show_n_products,
                            zeroResId = R.string.search_filter_no_product,
                            quantity = it,
                            args = it)
                }
            }
        }
    }

    var filters: List<UiFilterGroup> = listOf()
        set(value) {
            field = value.map { it.clone() }
            showFilterGroupListView()
        }

    private fun onBack() {
        showFilterGroupListView()
    }

    fun reset() = view.hide()

    fun clear() = compositeDisposable.clear()

    private fun showFilterGroupListView() = view.blink {
        headerViewManager.reset()
        FilterGroupListViewManager(headerViewManager,
                                   recyclerView,
                                   filters,
                                   { filterGroup -> showFilterListView(filterGroup) },
                                   ::onFilterSelectionChange)
    }

    private fun showFilterListView(filterGroup: UiFilterGroup) = view.blink {
        headerViewManager.reset()
        FilterListViewManager(headerViewManager,
                              recyclerView,
                              filterGroup.name,
                              filterGroup.filters,
                              ::onFilterSelectionChange)
    }

    private fun onFilterSelectionChange() {
        onFiltersSelectionUpdate(filters)
    }

}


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

    fun setResetAction(@StringRes featureTitle: Int, isEnabled: Boolean, onItemClicked: () -> Unit) {
        toolbar.menu.clear()
        toolbar.menu
                .add(featureTitle)
                .setEnabled(isEnabled)
                .setOnMenuItemClickListener { onItemClicked().let { true } }
                .setShowAsAction(SHOW_AS_ACTION_ALWAYS)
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
            menu.clear()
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
                                 private val onFilterGroupSelected: (UiFilterGroup) -> Unit,
                                 private val onFilterSelectionChange: () -> Unit) {
    init {
        header.setTitle(R.string.search_filter_title)
        recyclerView.adapter = ArrayAdapter(SimpleDelegate(R.layout.search_filter_group_item,
                                                           { view ->
                                                               FilterGroupView(view,
                                                                               { filterGroup -> onFilterGroupSelected(filterGroup) })
                                                           })).apply { setItems(filterGroups) }
        updateFilterButton()
    }

    private fun updateFilterButton() {
        header.setResetAction(string.search_filter_deselect_all,
                              filterGroups.any { it.filters.any { it.isSelected } },
                              ::deleteAllFilters)
    }

    private fun deleteAllFilters() {
        val selectedFilters = filterGroups.flatMap { it.filters }.filter { it.isSelected }
        if (selectedFilters.isEmpty()) return // avoid reloading data if nothing changed
        selectedFilters.forEach { it.isSelected = false }
        recyclerView.adapter.notifyDataSetChanged()
        onFilterSelectionChange()
        updateFilterButton()
    }

    class FilterGroupView(override val view: View,
                          private val onClick: (UiFilterGroup) -> Unit) : ViewHolderDelegate<UiFilterGroup> {
        private val nameView by view.bindView<TextView>(R.id.search_filter_name)
        private val selectedSummaryView by view.bindView<TextView>(R.id.search_filter_selected_summary)

        override fun bindItem(item: UiFilterGroup) {
            nameView.setText(item.name)
            selectedSummaryView.text = item.selectedFilters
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
                            filterGroupName: Int,
                            private val filters: List<UiFilter>,
                            private val onFilterSelectionChange: () -> Unit) {
    init {
        header.setTitle(filterGroupName)
        updateClearAction()
        header.enableBack()
        recyclerView.adapter = ArrayAdapter(SimpleDelegate(R.layout.search_filter_item,
                                                           { view -> FilterView(view, ::onFilterChange) })).apply { setItems(filters) }
    }

    private fun updateClearAction() {
        header.setResetAction(R.string.search_filter_deselect, isEnabled = filters.any { it.isSelected }) {
            val selectedFilters = filters.filter { it.isSelected }
            if (selectedFilters.isEmpty()) return@setResetAction // avoid reloading data if nothing changed
            selectedFilters.forEach { it.isSelected = false }
            recyclerView.adapter.notifyDataSetChanged()
            onFilterChange()
        }
    }

    private fun onFilterChange() {
        updateClearAction()
        onFilterSelectionChange()
    }

    class FilterView(override val view: View,
                     private val onFilterSelectionChange: () -> Unit) : ViewHolderDelegate<UiFilter> {
        private val nameView by view.bindView<TextView>(R.id.search_filter_name)
        private val checkBox by view.bindView<CheckBox>(R.id.search_filter_checkbox)

        override fun bindItem(item: UiFilter) {
            nameView.text = SpannableStringBuilder()
                    .append(item.name)
                    .append(' ')
                    .append(SpannableString(item.quantityLabel).apply {
                        setSpan(TextAppearanceSpan(view.context, style.AppTheme_TextAppearance_Legend), 0, length, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
                    })
            nameView.contentDescription = item.desc
            view.setOnClickListener {
                val newToggledState = !checkBox.isChecked
                item.isSelected = newToggledState
                checkBox.isChecked = newToggledState
                onFilterSelectionChange()
            }
            checkBox.isChecked = item.isSelected
        }

        override fun unbindItem() {
            view.removeOnClickListener()
        }
    }
}





