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
                                  filters = filters.map { it.toUiModel() },
                                  color = type.toColor(),
                                  type = type))
            }
        }
    }).toList()
}

enum class Mode {
    SEARCH, CATEGORY,PROSPECTUS
}

fun Query.Filter.toUiModel() = UiFilter(
        filter = this,
        name = name,
        quantityLabel = "($productCount)",
        desc = "$name ($productCount)"
)

fun Query.Filter.Type.toName(mode: Mode): Int = when (this) {
    Query.Filter.Type.BRAND -> R.string.search_filter_group_brands
    Query.Filter.Type.PROMO -> R.string.search_filter_group_promos
    Query.Filter.Type.CATEGORY -> if (mode == Mode.SEARCH) R.string.search_filter_group_universes else R.string.search_filter_group_subfamilies
    Query.Filter.Type.CRITERIA -> R.string.search_filter_group_criterias
    Query.Filter.Type.UNIVERSE -> R.string.search_filter_group_universes
}

fun Query.Filter.Type.toColor(): Int = when (this) {
    Query.Filter.Type.BRAND -> R.color.filter_brand
    Query.Filter.Type.CRITERIA -> R.color.filter_criteria
    Query.Filter.Type.PROMO -> R.color.filter_promo
    Query.Filter.Type.CATEGORY -> R.color.filter_category
    Query.Filter.Type.UNIVERSE -> R.color.filter_category
}
