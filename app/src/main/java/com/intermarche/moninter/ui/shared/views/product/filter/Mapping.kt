package com.intermarche.moninter.ui.shared.views.product.filter

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.search.Query


fun Collection<Query.Filter>.toUiModel(mode: Mode): List<UiFilterGroup> {
    val filterMap = groupBy { it.type }
    val filterTypeOrder = arrayOf(Query.Filter.Type.BRAND, Query.Filter.Type.CATEGORY, Query.Filter.Type.CRITERIA, Query.Filter.Type.PROMO)
    return filterTypeOrder.fold(mutableListOf<UiFilterGroup>(), { acc, type ->
        acc.apply {
            filterMap[type]?.let { filters ->
                val name = type.toName(mode)
                add(UiFilterGroup(id = name,
                                  name = name,
                                  filters = filters.map { it.toUiModel() }))
            }
        }
    }).toList()
}

enum class Mode {
    SEARCH, CATEGORY
}

private fun Query.Filter.toUiModel() = UiFilter(
        filter = this,
        name = name,
        quantityLabel = "($productCount)",
        desc = "$name ($productCount)"
)

private fun Query.Filter.Type.toName(mode: Mode): Int = when (this) {
    Query.Filter.Type.BRAND -> R.string.search_filter_group_brands
    Query.Filter.Type.PROMO -> R.string.search_filter_group_promos
    Query.Filter.Type.CATEGORY -> if (mode == Mode.SEARCH) R.string.search_filter_group_universes else R.string.search_filter_group_subfamilies
    Query.Filter.Type.CRITERIA -> R.string.search_filter_group_criterias
}
