package com.intermarche.moninter.ui.shared.views.product.filter

import com.intermarche.moninter.domain.product.search.Query

data class UiFilter(val filter: Query.Filter,
                    val name: String,
                    val label: String,
                    var isSelected: Boolean = false) {

    fun clone() = UiFilter(filter,
                           name,
                           label,
                           isSelected)
}

data class UiFilterGroup(val name: Int,
                         val filters: List<UiFilter>) {

    var selectedFilters: String? = null

    init {
        updateSelectedFilters()
    }

    fun updateSelectedFilters() {
        selectedFilters = filters.fold<UiFilter, String?>(null, { acc, filter ->
            if (filter.isSelected) acc ?: "" + "${filter.name} "
            else acc
        })
    }

    fun clone() = UiFilterGroup(name,
                                filters.map { it.clone() })
}
