package com.intermarche.moninter.ui.shared.views.product.filter

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.search.FilterGroup
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.BRAND
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.CATEGORY
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.PROMO

class UiFilter(val filter: Query.Filter,
               val isSelected: Boolean = false) {

    val name: String = filter.name
    val label: String = "${filter.name} (${filter.productCount})"
}


class UiFilterGroup(val filterGroup: FilterGroup) {

    val name: Int = filterGroup.name
    var selectedFilters: String? = null

    val filters: List<UiFilter> = filterGroup.filters.map { UiFilter(it) }

    fun updateSelectedFilters() {
        selectedFilters = filters.fold<UiFilter, String?>(null, { acc, filter ->
            if (filter.isSelected) acc ?: "" + "${filter.name} "
            else acc
        })
    }

    class Summary(
            val name: Int,
            var selectedFilters: String? = null)
}

val FilterGroup.name: Int
    get() = when (type) {
        BRAND -> R.string.search_filter_group_brands
        PROMO -> R.string.search_filter_group_promos
        CATEGORY -> R.string.search_filter_group_categories
        else -> throw IllegalArgumentException("Unknown group $type")
    }
