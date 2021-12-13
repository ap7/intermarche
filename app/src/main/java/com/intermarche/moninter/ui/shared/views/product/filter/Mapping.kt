package com.intermarche.moninter.ui.shared.views.product.filter

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.search.Query

enum class Mode {
    SEARCH, CATEGORY, PROSPECTUS
}

fun Query.Filter.Type.toName(mode: Mode): Int = when (this) {
    Query.Filter.Type.BRAND -> R.string.search_filter_group_brands
    Query.Filter.Type.PROMO -> R.string.search_filter_group_promos
    Query.Filter.Type.CATEGORY -> if (mode == Mode.SEARCH) R.string.search_filter_group_universes else R.string.search_filter_group_subfamilies
    Query.Filter.Type.CRITERIA -> R.string.search_filter_group_criterias
    Query.Filter.Type.UNIVERSE -> if (mode == Mode.PROSPECTUS) R.string.search_filter_group_subfamilies else R.string.search_filter_group_universes
}
