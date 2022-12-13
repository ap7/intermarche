package com.intermarche.moninter.ui.shared.views.product.filter

import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.domain.product.search.FilterType
import proguard.annotation.Keep

@Keep
sealed class Mode(
    val showSortSection: Boolean,
    val showItmOnlyProductFilter: Boolean
) {
    object Search : Mode(showSortSection = true, showItmOnlyProductFilter = true)
    object Category : Mode(showSortSection = true, showItmOnlyProductFilter = true)
    object Prospectus : Mode(showSortSection = false, showItmOnlyProductFilter = false)
    object SearchMkp : Mode(showSortSection = false, showItmOnlyProductFilter = false)
    companion object {
        fun values(): Array<Mode> {
            return arrayOf(Search, Category, Prospectus, SearchMkp)
        }

        fun valueOf(value: String): Mode {
            return when (value) {
                "SEARCH" -> Search
                "CATEGORY" -> Category
                "PROSPECTUS" -> Prospectus
                "SEARCH_MKP" -> SearchMkp
                else -> throw IllegalArgumentException(
                    "No object com.intermarche.moninter.ui.shared.views.product.filter.Mode.$value"
                )
            }
        }
    }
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
