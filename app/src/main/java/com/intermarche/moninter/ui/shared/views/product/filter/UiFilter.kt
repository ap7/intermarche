package com.intermarche.moninter.ui.shared.views.product.filter

import com.intermarche.moninter.domain.product.search.Query

data class UiFilter(val filter: Query.Filter,
                    val name: String,
                    val label: CharSequence,
                    var isSelected: Boolean = false) {

    fun clone() = UiFilter(filter,
                           name,
                           label,
                           isSelected)
}

data class UiFilterGroup(val name: Int,
                         val filters: List<UiFilter>) {

    var selectedFilters: String? = null
        get() = filters.filter { it.isSelected }.joinToString(
                separator = ", ",
                transform = UiFilter::name
        )


    fun clone() = UiFilterGroup(name,
                                filters.map { it.clone() })
}
