package com.intermarche.moninter.ui.shared.views.product.filter

import android.content.Context
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.product.search.Query
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class MappingTest {

    lateinit var data: Data
    lateinit var context:Context
    @Before
    fun before() {
        data = Data()
        context = RuntimeEnvironment.application
    }

    @Test
    fun should_convert_filter_for_search() {
        val filters = data.all
        val expectedUiFilters = listOf(UiFilterGroup(R.string.search_filter_group_brands,
                                                     listOf(UiFilter(data.filter41, "nom41", "nom41 (410)"),
                                                            UiFilter(data.filter22, "nom22", "nom22 (220)"))),
                                       UiFilterGroup(R.string.search_filter_group_universes,
                                                     listOf(UiFilter(data.filter11, "nom11", "nom11 (110)"),
                                                            UiFilter(data.filter32, "nom32", "nom32 (320)"))),
                                       UiFilterGroup(R.string.search_filter_group_criterias,
                                                     listOf(UiFilter(data.filter31, "nom31", "nom31 (310)"),
                                                            UiFilter(data.filter12, "nom12", "nom12 (120)"))),
                                       UiFilterGroup(R.string.search_filter_group_promos,
                                                     listOf(UiFilter(data.filter21, "nom21", "nom21 (210)"),
                                                            UiFilter(data.filter42, "nom42", "nom42 (420)"))))

        // Lazily compare data class toString(), because labels are Spannables and not Strings.
        Truth.assertThat(filters.toUiModel(context, Mode.SEARCH).toString()).isEqualTo(expectedUiFilters.toString())
    }

    @Test
    fun should_convert_filter_for_families() {
        val filters = data.all
        val expectedUiFilters = listOf(UiFilterGroup(R.string.search_filter_group_brands,
                                                     listOf(UiFilter(data.filter41, "nom41", "nom41 (410)"),
                                                            UiFilter(data.filter22, "nom22", "nom22 (220)"))),
                                       UiFilterGroup(R.string.search_filter_group_subfamilies,
                                                     listOf(UiFilter(data.filter11, "nom11", "nom11 (110)"),
                                                            UiFilter(data.filter32, "nom32", "nom32 (320)"))),
                                       UiFilterGroup(R.string.search_filter_group_criterias,
                                                     listOf(UiFilter(data.filter31, "nom31", "nom31 (310)"),
                                                            UiFilter(data.filter12, "nom12", "nom12 (120)"))),
                                       UiFilterGroup(R.string.search_filter_group_promos,
                                                     listOf(UiFilter(data.filter21, "nom21", "nom21 (210)"),
                                                            UiFilter(data.filter42, "nom42", "nom42 (420)"))))

        // Lazily compare data class toString(), because labels are Spannables and not Strings.
        Truth.assertThat(filters.toUiModel(context, Mode.CATEGORY).toString()).isEqualTo(expectedUiFilters.toString())
    }

    @Test
    fun should_clone() {
        // Given
        val filters = data.all.toUiModel(context, Mode.SEARCH)
        val same = filters.map { it }
        val cloned = same.map { it.clone() }
        // When
        filters.first().filters.first().isSelected = true
        // Then
        Truth.assertThat(filters).isEqualTo(same)
        Truth.assertThat(filters).isNotEqualTo(cloned)
    }
}

class Data {
    val filter11 = Query.Filter(11, Query.Filter.Type.CATEGORY, "nom11", 110)
    val filter21 = Query.Filter(21, Query.Filter.Type.PROMO, "nom21", 210)
    val filter31 = Query.Filter(31, Query.Filter.Type.CRITERIA, "nom31", 310)
    val filter41 = Query.Filter(41, Query.Filter.Type.BRAND, "nom41", 410)
    val filter12 = Query.Filter(12, Query.Filter.Type.CRITERIA, "nom12", 120)
    val filter22 = Query.Filter(22, Query.Filter.Type.BRAND, "nom22", 220)
    val filter32 = Query.Filter(32, Query.Filter.Type.CATEGORY, "nom32", 320)
    val filter42 = Query.Filter(42, Query.Filter.Type.PROMO, "nom42", 420)

    val all = listOf(filter11,
                     filter21,
                     filter31,
                     filter41,
                     filter12,
                     filter22,
                     filter32,
                     filter42)
}