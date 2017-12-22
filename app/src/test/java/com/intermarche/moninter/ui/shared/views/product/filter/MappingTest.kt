package com.intermarche.moninter.ui.shared.views.product.filter

import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.search.Query
import org.junit.Test


class MappingTest {

    @Test
    fun should_convert_filter_for_search() {
        val filters = listOf(filter11,
                             filter21,
                             filter31,
                             filter41,
                             filter12,
                             filter22,
                             filter32,
                             filter42)
        val expectedUiFilters = listOf(UiFilterGroup(R.string.search_filter_group_brands,
                                                     listOf(UiFilter(filter41, "nom41", "nom41 (410)"),
                                                            UiFilter(filter22, "nom22", "nom22 (220)"))),
                                       UiFilterGroup(R.string.search_filter_group_universes,
                                                     listOf(UiFilter(filter11, "nom11", "nom11 (110)"),
                                                            UiFilter(filter32, "nom32", "nom32 (320)"))),
                                       UiFilterGroup(R.string.search_filter_group_criterias,
                                                     listOf(UiFilter(filter31, "nom31", "nom31 (310)"),
                                                            UiFilter(filter12, "nom12", "nom12 (120)"))),
                                       UiFilterGroup(R.string.search_filter_group_promos,
                                                     listOf(UiFilter(filter21, "nom21", "nom21 (210)"),
                                                            UiFilter(filter42, "nom42", "nom42 (420)"))))

        Truth.assertThat(filters.toUiModel(Mode.SEARCH)).isEqualTo(expectedUiFilters)
    }

    @Test
    fun should_convert_filter_for_families() {
        val filters = listOf(filter11,
                             filter21,
                             filter31,
                             filter41,
                             filter12,
                             filter22,
                             filter32,
                             filter42)
        val expectedUiFilters = listOf(UiFilterGroup(R.string.search_filter_group_brands,
                                                     listOf(UiFilter(filter41, "nom41", "nom41 (410)"),
                                                            UiFilter(filter22, "nom22", "nom22 (220)"))),
                                       UiFilterGroup(R.string.search_filter_group_subfamilies,
                                                     listOf(UiFilter(filter11, "nom11", "nom11 (110)"),
                                                            UiFilter(filter32, "nom32", "nom32 (320)"))),
                                       UiFilterGroup(R.string.search_filter_group_criterias,
                                                     listOf(UiFilter(filter31, "nom31", "nom31 (310)"),
                                                            UiFilter(filter12, "nom12", "nom12 (120)"))),
                                       UiFilterGroup(R.string.search_filter_group_promos,
                                                     listOf(UiFilter(filter21, "nom21", "nom21 (210)"),
                                                            UiFilter(filter42, "nom42", "nom42 (420)"))))

        Truth.assertThat(filters.toUiModel(Mode.CATEGORY)).isEqualTo(expectedUiFilters)
    }
}

val filter11 = Query.Filter(11, Query.Filter.Type.CATEGORY, "nom11", 110)
val filter21 = Query.Filter(21, Query.Filter.Type.PROMO, "nom21", 210)
val filter31 = Query.Filter(31, Query.Filter.Type.CRITERIA, "nom31", 310)
val filter41 = Query.Filter(41, Query.Filter.Type.BRAND, "nom41", 410)
val filter12 = Query.Filter(12, Query.Filter.Type.CRITERIA, "nom12", 120)
val filter22 = Query.Filter(22, Query.Filter.Type.BRAND, "nom22", 220)
val filter32 = Query.Filter(32, Query.Filter.Type.CATEGORY, "nom32", 320)
val filter42 = Query.Filter(42, Query.Filter.Type.PROMO, "nom42", 420)