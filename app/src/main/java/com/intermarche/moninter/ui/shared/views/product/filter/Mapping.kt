package com.intermarche.moninter.ui.shared.views.product.filter

import androidx.annotation.Keep
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.domain.product.search.FilterType

enum class SortCriteria { NONE, PRICE, ALL }

@Keep
sealed class Mode(open val sortCriteria: SortCriteria) {
    @Keep
    object Search : Mode(sortCriteria = SortCriteria.ALL)

    @Keep
    data class Category(override val sortCriteria: SortCriteria = SortCriteria.ALL) :
        Mode(SortCriteria.ALL)

    @Keep
    object Prospectus : Mode(sortCriteria = SortCriteria.NONE)

    @Keep
    object SearchMkp : Mode(sortCriteria = SortCriteria.PRICE)
}

fun FilterType.toName(mode: Mode): String = when (this) {
    FilterType.BRAND -> getStringI18N(R.string.search_filter_group_brands)
    FilterType.PROMO -> getStringI18N(R.string.search_filter_group_promos)
    FilterType.CATEGORY -> getStringI18N(R.string.search_filter_group_subfamilies)
    FilterType.CRITERIA -> getStringI18N(R.string.search_filter_group_criterias)
    FilterType.UNIVERSE -> getStringI18N(
        if (mode == Mode.Prospectus) {
            R.string.search_filter_group_subfamilies
        } else {
            R.string.search_filter_group_universes
        },
    )
    else -> this.value
}
