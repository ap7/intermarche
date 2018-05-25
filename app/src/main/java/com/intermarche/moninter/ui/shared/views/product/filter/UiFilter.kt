package com.intermarche.moninter.ui.shared.views.product.filter

import android.support.annotation.StringRes
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.search.Query

data class UiFilter(val filter: Query.Filter,
                    val name: String,
                    val desc: String,
                    val quantityLabel: String,
                    var isSelected: Boolean = false) {

    fun clone() = UiFilter(filter,
                           name,
                           desc,
                           quantityLabel,
                           isSelected)
}

data class UiFilterGroup(@StringRes val id: Int,
                         val name: Int,
                         val filters: List<UiFilter>,
                         val color: Int = R.color.white,
                         val type: Query.Filter.Type) {

    val selectedFilters: String?
        get() = filters.filter { it.isSelected }.joinToString(
                separator = ", ",
                transform = UiFilter::name
        )


    fun clone() = UiFilterGroup(id = id,
                                name = name,
                                filters = filters.map { it.clone() },
                                color = color,
                                type = type)
}

fun Collection<UiFilterGroup>.clone() = map { it.clone() }

