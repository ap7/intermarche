package com.intermarche.moninter.ui.shared.views.product.filter

import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.TextAppearanceSpan
import android.view.LayoutInflater
import android.view.MenuItem.SHOW_AS_ACTION_ALWAYS
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.R.style
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.map
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.SimpleDelegate
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.blink
import com.intermarche.moninter.utils.findById
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.removeNavigationOnClickListener
import com.intermarche.moninter.utils.removeOnClickListener
import com.intermarche.moninter.utils.setQuantityText
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.tint
import com.intermarche.moninter.utils.toEpochMilli
import com.intermarche.moninter.utils.unsafeLazy

class SearchFilterViewManager(private val view: View,
                              private val onFiltersSelectionUpdate: (List<UiFilterGroup>) -> Unit,
                              private val onFinished: () -> Unit) {

    private val recyclerView by unsafeLazy {
        view.findViewById<RecyclerView>(R.id.search_filter_list).apply {
            layoutManager = LinearLayoutManager(context)
            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
        }
    }
    private val headerViewManager = HeaderViewManager(view.findViewById(R.id.search_filter_header),
                                                      ::onBack)
    private val filterGroupListViewManager = FilterGroupListViewManager(headerViewManager,
                                                                        recyclerView,
                                                                        { filterGroup -> view.blink { showFilterListView(filterGroup) } },
                                                                        ::onFilterSelectionChange)
    private val filterListViewManager = FilterListViewManager(headerViewManager,
                                                              recyclerView,
                                                              ::onFilterSelectionChange)
    private val applyButton = view.findById<LoadingButton>(R.id.search_filter_submit).apply {
        setOnClickListener { onFinished() }
    }

    private var filters: List<UiFilterGroup> = listOf()
        set(value) {
            field = value.clone()
            if (currentFilterGroupId == null) showFilterGroupListView()
            else showFilterListView(field.first { it.id == currentFilterGroupId })
        }

    private var currentFilterGroupId: Int? = null

    fun bindData(data: State<Model>) {
        if (data.success) {
            filters = data.asSuccess().data.filters
        }
        updateApplyButtonStatus(data.map { it.productCount })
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
                            args = *arrayOf(it))
                }
            }
        }
    }

    private fun onBack() {
        view.blink { showFilterGroupListView() }
    }

    fun reset() {
        currentFilterGroupId = null
        view.hide()
    }

    private fun showFilterGroupListView() {
        currentFilterGroupId = null
        headerViewManager.reset()
        filterGroupListViewManager.show(filters)
        view.show()
    }

    private fun showFilterListView(filterGroup: UiFilterGroup) {
        currentFilterGroupId = filterGroup.id
        headerViewManager.reset()
        filterListViewManager.show(filterGroup.name, filterGroup.filters)
    }

    private fun onFilterSelectionChange() {
        onFiltersSelectionUpdate(filters)
    }

    data class Model(val filters: List<UiFilterGroup>,
                     val productCount: Int)
}


/* ******************** */
/*  Header ViewManager  */
/* ******************** */

class HeaderViewManager(private val toolbar: Toolbar,
                        private val onBack: () -> Unit) {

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
                                 private val onFilterGroupSelected: (UiFilterGroup) -> Unit,
                                 private val onFilterSelectionChange: () -> Unit) {

    private val adapter = ArrayAdapter(SimpleDelegate(R.layout.search_filter_group_item,
                                                      { view ->
                                                          FilterGroupView(view,
                                                                          { filterGroup -> onFilterGroupSelected(filterGroup) })
                                                      }))
    private var filterGroups: List<UiFilterGroup> = emptyList()
        set(value) {
            field = value
            recyclerView.adapter = adapter.apply { setItems(value) }
        }

    fun show(filterGroups: List<UiFilterGroup>) {
        this.filterGroups = filterGroups
        header.setTitle(R.string.search_filter_title)
        updateFilterButton()
    }

    private fun updateFilterButton() {
        header.setResetAction(string.search_filter_deselect_all,
                              filterGroups.any { group -> group.filters.any { it.isSelected } },
                              ::deleteAllFilters)
    }

    private fun deleteAllFilters() {
        val selectedFilters = filterGroups.flatMap { it.filters }.filter { it.isSelected }
        if (selectedFilters.isEmpty()) return // avoid reloading data if nothing changed
        selectedFilters.forEach { it.isSelected = false }
        recyclerView.adapter?.notifyDataSetChanged()
        onFilterSelectionChange()
        updateFilterButton()
    }

    class FilterGroupView(override val view: View,
                          private val onClick: (UiFilterGroup) -> Unit) : ViewHolderDelegate<UiFilterGroup> {
        private val nameView by view.bindView<TextView>(R.id.search_filter_name)
        private val selectedSummaryView by view.bindView<TextView>(R.id.search_filter_selected_summary)
        private val badgeView by view.bindView<View>(R.id.search_filter_badge)

        override fun bindItem(item: UiFilterGroup) {
            nameView.setText(item.name)
            badgeView.background.tint(view.context.getColorCompat(item.color))
            selectedSummaryView.wording = item.selectedFilters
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
class FilerItemAdapter(private val onFilterSelectionChange: () -> Unit) : RecyclerView.Adapter<FilterView>() {
    val items = ArrayList<UiFilter>()
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilterView {
        return FilterView(view = LayoutInflater.from(parent.context).inflate(R.layout.search_filter_item, parent, false), onFilterSelectionChange = onFilterSelectionChange)
    }

    override fun getItemCount() = items.size
    override fun onBindViewHolder(holder: FilterView, position: Int) {
        holder.bindItem(item = items[position])
    }

    override fun onViewRecycled(holder: FilterView) {
        super.onViewRecycled(holder)
        holder.unbindItem()
    }

    fun setItems(filters: List<UiFilter>) {
        items.clear()
        items.addAll(filters)
        notifyDataSetChanged()
    }
}

class FilterView(private val onFilterSelectionChange: () -> Unit, val view: View) : RecyclerView.ViewHolder(view) {
    private val nameView by view.bindView<TextView>(R.id.search_filter_name)
    private val checkBox by view.bindView<CheckBox>(R.id.search_filter_checkbox)

    fun bindItem(item: UiFilter) {
        nameView.wording = SpannableStringBuilder()
                .append(item.name)
                .append(' ')
                .append(SpannableString(item.quantityLabel).apply {
                    setSpan(TextAppearanceSpan(view.context, style.AppTheme_TextAppearance_Legend), 0, length, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
                })
        nameView.contentDescription = item.desc
        view.setOnClickListener {
            val newToggledState = !checkBox.isChecked
            item.isSelected = newToggledState
            item.filter.lastUpdateTimeStamp = now().toEpochMilli()
            checkBox.isChecked = newToggledState
            onFilterSelectionChange()
        }
        checkBox.isChecked = item.isSelected
    }

    fun unbindItem() {
        view.removeOnClickListener()
    }
}

class FilterListViewManager(private val header: HeaderViewManager,
                            private val recyclerView: RecyclerView,
                            private val onFilterSelectionChange: () -> Unit) {
    private val adapter = FilerItemAdapter(onFilterSelectionChange)
    private var filters: List<UiFilter> = emptyList()
        set(value) {
            field = value
            adapter.setItems(value)
        }
    private var groupName: Int = 0
    fun show(groupName: Int, filters: List<UiFilter>) {
        if (recyclerView.adapter !is FilerItemAdapter) {
            recyclerView.adapter = adapter
        }
        this.filters = filters
        this.groupName = groupName
        header.setTitle(groupName)
        updateClearAction()
        header.enableBack()
    }

    private fun updateClearAction() {
        header.setResetAction(R.string.search_filter_deselect, isEnabled = filters.any { it.isSelected }) {
            val selectedFilters = filters.filter { it.isSelected }
            if (selectedFilters.isEmpty()) return@setResetAction // avoid reloading data if nothing changed
            selectedFilters.forEach { it.isSelected = false }
            recyclerView.adapter?.notifyDataSetChanged()
            onFilterChange()
        }
    }

    private fun onFilterChange() {
        updateClearAction()
        onFilterSelectionChange()
    }


}





