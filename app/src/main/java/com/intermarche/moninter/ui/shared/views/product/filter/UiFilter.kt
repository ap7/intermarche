package com.intermarche.moninter.ui.shared.views.product.filter

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.search.Query

data class UiFilter(val filter: Query.Filter,
                    val name: String,
                    val desc: String,
                    val quantityLabel: String,
                    var isSelected: Boolean = false,
                    var timeStamp: Long = 0) {

    fun clone() = UiFilter(filter,
                           name,
                           desc,
                           quantityLabel,
                           isSelected,
                           timeStamp)
}

data class UiFilterGroup(val id: Int,
                         val name: Int,
                         val filters: List<UiFilter>,
                         val color: Int = R.color.white) {

    val selectedFilters: String?
        get() = filters.filter { it.isSelected }.joinToString(
                separator = ", ",
                transform = UiFilter::name
        )


    fun clone() = UiFilterGroup(id = id,
                                name = name,
                                filters = filters.map { it.clone() },
                                color = color)
}

fun Collection<UiFilterGroup>.clone() = map { it.clone() }

