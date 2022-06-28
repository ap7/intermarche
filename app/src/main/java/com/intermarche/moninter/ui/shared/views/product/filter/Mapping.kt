package com.intermarche.moninter.ui.shared.views.product.filter

import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.domain.product.search.FilterType

enum class Mode {
    SEARCH, CATEGORY, PROSPECTUS
}

fun FilterType.toName(mode: Mode): String = when (this) {
    FilterType.BRAND -> getStringI18N(R.string.search_filter_group_brands)
    FilterType.PROMO -> getStringI18N(R.string.search_filter_group_promos)
    FilterType.CATEGORY -> getStringI18N(
        if (mode == Mode.SEARCH)
            R.string.search_filter_group_universes
        else R.string.search_filter_group_subfamilies
    )
    FilterType.CRITERIA -> getStringI18N(R.string.search_filter_group_criterias)
    FilterType.UNIVERSE -> getStringI18N(
        if (mode == Mode.PROSPECTUS) R.string.search_filter_group_subfamilies
        else R.string.search_filter_group_universes
    )
    else -> this.value
}
