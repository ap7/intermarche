package com.intermarche.moninter.ui.shared.views.product.filter

import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.domain.product.search.FilterType
import proguard.annotation.Keep

@Keep
sealed class Mode(
    open val showSortSection: Boolean,
    open val showItmOnlyProductFilter: Boolean
) {
    @Keep
    object Search : Mode(showSortSection = true, showItmOnlyProductFilter = true)

    @Keep
    data class Category(
        override val showSortSection: Boolean = true,
        override val showItmOnlyProductFilter: Boolean = true
    ) : Mode(showSortSection, showItmOnlyProductFilter)

    @Keep
    object Prospectus : Mode(showSortSection = false, showItmOnlyProductFilter = false)

    @Keep
    object SearchMkp : Mode(showSortSection = false, showItmOnlyProductFilter = false)
}

fun FilterType.toName(mode: Mode): String = when (this) {
    FilterType.BRAND -> getStringI18N(R.string.search_filter_group_brands)
    FilterType.PROMO -> getStringI18N(R.string.search_filter_group_promos)
    FilterType.CATEGORY -> getStringI18N(R.string.search_filter_group_subfamilies)
    FilterType.CRITERIA -> getStringI18N(R.string.search_filter_group_criterias)
    FilterType.UNIVERSE -> getStringI18N(
        if (mode == Mode.Prospectus) R.string.search_filter_group_subfamilies
        else R.string.search_filter_group_universes
    )
    else -> this.value
}
