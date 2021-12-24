package com.intermarche.moninter.ui.account.loyalty.voucher

import android.content.Context
import android.view.MenuItem
import android.view.MenuItem.OnMenuItemClickListener
import androidx.annotation.VisibleForTesting
import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.recyclerview.widget.DividerItemDecoration
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.domain.loyalty.voucher.FilterType
import com.intermarche.moninter.domain.loyalty.voucher.FilterType.BRAND
import com.intermarche.moninter.domain.loyalty.voucher.FilterType.CATEGORY
import com.intermarche.moninter.domain.loyalty.voucher.VoucherFilter
import com.intermarche.moninter.domain.loyalty.voucher.VoucherFilteringRules
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.databinding.NavigationMenuBinding

class VoucherCountAvailableAndFiltersViewModel(
    val voucherFilterRules: VoucherFilteringRules,
    private val onOpenFilterClick: (() -> Unit)? = null,
    private val onFilterButtonClick: (() -> Unit)? = null,
    private val onNewFilterSelected: (() -> Unit)? = null,
    private val onBackClick: (() -> Unit)? = null
) : BaseObservable() {

    var allVouchers = emptyList<DownloadableVoucher>()

    var available: List<DownloadableVoucher> = emptyList()
        set(value) {
            field = value
            notifyChange()
        }

    @get:Bindable
    val availableCount
        get() = available.size

    @get:Bindable
    val visible: Boolean
        get() = available.isNotEmpty()

    @get:Bindable
    val hasfilter: Boolean
        get() = hasCategories || hasBrands

    /**
     * Filters
     */
    @VisibleForTesting
    var brandsFiltersList: List<VoucherFilter> = emptyList()

    @VisibleForTesting
    var categoriesFiltersList: List<VoucherFilter> = emptyList()

    val addedFiltersList = mutableListOf<VoucherFilter>()

    /**
     * Set filters and prepare drawer fragment View
     */
    fun setFilters(brands: List<VoucherFilter>, categories: List<VoucherFilter>) {
        brandsFiltersList = brands
        categoriesFiltersList = categories
        notifyChange()
    }

    val isDrawerOpen = ObservableBoolean(false)

    var titleTextRes = R.string.voucher_filters_filter
        set(value) {
            field = value
            notifyChange()
        }

    val validateButtonTextRes: Int = R.plurals.voucher_filters_validate_button
    val validateButtonTextArg: Array<Any>
        get() = arrayOf(availableCount)
    val validateButtonTextIsPlural = true

    @get:Bindable
    val hasCategories: Boolean
        get() = categoriesFiltersList.isNotEmpty()

    @get:Bindable
    val hasBrands: Boolean
        get() = brandsFiltersList.isNotEmpty()

    @get:Bindable
    val hasCategoriesSelected: Boolean
        get() = addedFiltersList.filter { it.type == CATEGORY }.isNotEmpty()

    @get:Bindable
    val categoriesSelected: String
        get() = addedFiltersList.filter { it.type == CATEGORY }
            .joinToString(separator = ", ") { it.name }

    @get:Bindable
    val hasBrandsSelected: Boolean
        get() = addedFiltersList.filter { it.type == BRAND }.isNotEmpty()

    @get:Bindable
    val brandsSelected: String
        get() = addedFiltersList.filter { it.type == BRAND }
            .joinToString(separator = ", ") { it.name }

    fun getItemDecoration(context: Context) =
        listOf(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))

    val loadedFilters = ObservableArrayList<AutobindedViewModel>()

    fun openFilters() {
        onFilterButtonClick?.invoke()
    }

    fun openCategories() {
        updateCategoriesList()
        titleTextRes = R.string.voucher_filters_categories
        setFiltersMenuOption(
            R.string.voucher_filters_delete,
            hasCategoriesSelected,
            MenuItem.OnMenuItemClickListener { deleteFilter(CATEGORY).let { true } }
        )
        onOpenFilterClick?.invoke()
    }

    private fun setFiltersMenuOption(
        title: Int,
        isEnabled: Boolean,
        clickListener: OnMenuItemClickListener
    ) {
        filterMenuBinding = listOf(
            NavigationMenuBinding(
                titleRes = title,
                isEnabled = isEnabled,
                listener = clickListener
            )
        )
    }

    private fun updateCategoriesList() {
        val categoriesThatHasVouchers = voucherFilterRules.getRelevantFilters(
            allVouchers,
            addedFiltersList,
            categoriesFiltersList,
            CATEGORY
        )
        loadedFilters.clear()
        loadedFilters.addAll(
            categoriesThatHasVouchers.sortedBy { (item, _) -> item.name }
                .map { (item, count) ->
                    VouchersFilterItemViewModel(
                        item = item,
                        count = count,
                        type = CATEGORY,
                        onItemClick = ::addOrRemoveFilter
                    )
                        .apply {
                            isSelected = addedFiltersList.contains(item)
                        }
                }
        )
    }

    fun openBrands() {
        updateBrandsList()
        titleTextRes = R.string.voucher_filters_brands
        setFiltersMenuOption(
            R.string.voucher_filters_delete,
            hasBrandsSelected,
            MenuItem.OnMenuItemClickListener { deleteFilter(BRAND).let { true } }
        )
        onOpenFilterClick?.invoke()
    }

    private fun updateBrandsList() {
        val categoriesThatHasVouchers = voucherFilterRules.getRelevantFilters(
            allVouchers,
            addedFiltersList,
            brandsFiltersList,
            BRAND
        )
        loadedFilters.clear()
        loadedFilters.addAll(
            categoriesThatHasVouchers.sortedBy { (item, _) -> item.name }
                .map { (item, count) ->
                    VouchersFilterItemViewModel(
                        item = item,
                        count = count,
                        type = BRAND,
                        onItemClick = ::addOrRemoveFilter
                    )
                        .apply {
                            isSelected = addedFiltersList.contains(item)
                        }
                }
        )
    }

    @VisibleForTesting
    fun addOrRemoveFilter(voucherFilter: VoucherFilter, isSelected: Boolean) {

        if (isSelected && !addedFiltersList.contains(voucherFilter)) addedFiltersList.add(
            voucherFilter
        ) else addedFiltersList.removeAll { it == voucherFilter }
        onNewFilterSelected?.invoke()
        if (voucherFilter.type == BRAND)
            setFiltersMenuOption(
                R.string.voucher_filters_delete,
                hasBrandsSelected,
                MenuItem.OnMenuItemClickListener { deleteFilter(BRAND).let { true } }
            )
        else
            setFiltersMenuOption(
                R.string.voucher_filters_delete,
                hasCategoriesSelected,
                MenuItem.OnMenuItemClickListener { deleteFilter(CATEGORY).let { true } }
            )
    }

    fun closeDrawer() {
        isDrawerOpen.set(false)
    }

    val backIcon = R.drawable.ic_arrow_back
    fun backToMainFragment() {
        onBackClick?.invoke()
    }

    fun deleteAllFilters() {
        addedFiltersList.clear()
        onNewFilterSelected?.invoke()
    }

    @get:Bindable
    val mainMenuBinding: List<NavigationMenuBinding>
        get() = listOf(
            NavigationMenuBinding(
                titleRes = R.string.voucher_filters_delete_all,
                isEnabled = addedFiltersList.isNotEmpty(),
                listener = MenuItem.OnMenuItemClickListener { deleteAllFilters().let { true } }
            )
        )

    var filterMenuBinding = emptyList<NavigationMenuBinding>()

    fun deleteFilter(type: FilterType) {
        addedFiltersList.removeAll { it.type == type }
        onNewFilterSelected?.invoke()
        if (type == BRAND) {
            updateBrandsList()
            setFiltersMenuOption(
                R.string.voucher_filters_delete,
                hasBrandsSelected,
                MenuItem.OnMenuItemClickListener { deleteFilter(BRAND).let { true } }
            )
        }
        if (type == CATEGORY) {
            updateCategoriesList()
            setFiltersMenuOption(
                R.string.voucher_filters_delete,
                hasCategoriesSelected,
                MenuItem.OnMenuItemClickListener { deleteFilter(CATEGORY).let { true } }
            )
        }
    }
}
