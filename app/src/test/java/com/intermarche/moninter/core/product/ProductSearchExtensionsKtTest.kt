package com.intermarche.moninter.core.product

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.BRAND
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.CATEGORY
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilter
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.ui.shared.views.product.filter.clone
import com.intermarche.moninter.utils.withPredicates
import org.junit.Test
import com.intermarche.moninter.ui.shared.views.product.filter.Data as FilterData

class ProductSearchExtensionsKtTest {

    val b1 = Query.Filter("1", BRAND, "b1", 10)
    val b2 = Query.Filter("2", BRAND, "b2", 11)
    val b3 = Query.Filter("3", BRAND, "b3", 12)
    val c1 = Query.Filter("4", CATEGORY, "c1", 13)
    val c2 = Query.Filter("5", CATEGORY, "c2", 14)
    val c3 = Query.Filter("6", CATEGORY, "c3", 15)

    private val filterData = FilterData()

    @Test
    fun should_extract_and_map_ui_selected_filters_to_query_filters() {
        //given
        val uiFilters = filterData.ui.let { uiFilters ->
            uiFilters.allInFamilies.clone().apply {
                forEach { it.filters.forEach { if (it.name in listOf(uiFilters.filter11.name, uiFilters.filter41.name)) it.isSelected = true } }
            }
        }

        val expected = listOf(filterData.domain.filter11, filterData.domain.filter41)
        //when
        val selectedFilters = uiFilters.toSelectedFilters()
        //then
        assertThat(selectedFilters).containsAllIn(expected)
    }

    @Test
    fun should_sort_extracted_query_filters_by_descending_timestamp() {
        //given
        val oldestTimeStamp = 100L
        val inBetweenTimeStamp = 300L
        val newestTimeStamp = 500L

        val queryFilter41 = filterData.domain.filter41.apply { lastUpdateTimeStamp = newestTimeStamp }
        val queryFilter31 = filterData.domain.filter31.apply { lastUpdateTimeStamp = inBetweenTimeStamp }
        val queryFilter11 = filterData.domain.filter11.apply { lastUpdateTimeStamp = oldestTimeStamp }

        val uiFiltersWithSelectedFilters = filterData.ui.let { uiFilters ->
            uiFilters.allInFamilies.clone().apply {
                forEach { it.filters.forEach { if (it.name in listOf(uiFilters.filter11.name, uiFilters.filter41.name, uiFilters.filter31.name)) it.isSelected = true } }
            }
        }

        val expected = listOf(queryFilter41, queryFilter31, queryFilter11)

        //when
        val selectedFilters = uiFiltersWithSelectedFilters.toSelectedFilters()
        //then
        assertThat(selectedFilters).containsAllIn(expected).inOrder()
    }

    @Test
    fun should_map_with_selection_keep_filters_when_selected() {
        // Given
        val filters = listOf(
                UiFilterGroup(1, 1, listOf(
                        UiFilter(b1, "filter1", "desc1", "3 produits", false),
                        UiFilter(b2, "filter2", "desc2", "4 produits", false),
                        UiFilter(b3, "filter3", "desc3", "5 produits", false)
                ), type = BRAND),
                UiFilterGroup(1, 1, listOf(
                        UiFilter(c1, "filter4", "desc1", "3 produits", false),
                        UiFilter(c2, "filter5", "desc2", "4 produits", false),
                        UiFilter(c3, "filter6", "desc3", "5 produits", false)
                ), type = CATEGORY)
        )
        val whatWasSelected = listOf(b1)

        // When
        val selectedFilters = filters.applySelections(whatWasSelected)

        // Then
        assertThat(selectedFilters).hasSize(2)

        assertThat(selectedFilters[0].filters).hasSize(3)
        assertThat(selectedFilters[0].filters).withPredicates().contains {
            it is UiFilter && it.filter == b1 && it.isSelected
        }
        assertThat(selectedFilters[0].filters).withPredicates().doesNotContain {
            it is UiFilter && it.filter != b1 && it.isSelected
        }

        assertThat(selectedFilters[1].filters).withPredicates().contains {
            it is UiFilter && !it.isSelected
        }
    }

    @Test
    fun should_map_with_selection_keep_filters_when_contents_have_changed() {
        // Given
        val filters = listOf(
                UiFilterGroup(1, 1, listOf(
                        UiFilter(b1, "filter1", "desc1", "3 produits", false),
                        UiFilter(b2, "filter2", "desc2", "4 produits", false),
                        UiFilter(b3, "filter3", "desc3", "5 produits", false)
                ), type = BRAND),
                UiFilterGroup(1, 1, listOf(
                        UiFilter(c1, "filter4", "desc1", "3 produits", false),
                        UiFilter(c2, "filter5", "desc2", "4 produits", false),
                        UiFilter(c3, "filter6", "desc3", "5 produits", false)
                ), type = CATEGORY)
        )
        val whatWasSelected = listOf(b1.copy(productCount = 190283)) // product count does not match

        // When
        val selectedFilters = filters.applySelections(whatWasSelected)

        // Then
        assertThat(selectedFilters).hasSize(2)

        assertThat(selectedFilters[0].filters).hasSize(3)
        assertThat(selectedFilters[0].filters).withPredicates().contains {
            it is UiFilter && it.filter == b1 && it.isSelected
        }
        assertThat(selectedFilters[0].filters).withPredicates().doesNotContain {
            it is UiFilter && it.filter != b1 && it.isSelected
        }

        assertThat(selectedFilters[1].filters).withPredicates().contains {
            it is UiFilter && !it.isSelected
        }
    }

    @Test
    fun should_map_with_selection_keep_old_selected_filters_when_they_are_no_more_present_in_new_set() {
        // Given
        val filters = listOf(
                UiFilterGroup(1, 1, listOf(
                        UiFilter(b3, "filter3", "desc3", "5 produits", false)
                ), type = BRAND),
                UiFilterGroup(1, 1, listOf(
                        UiFilter(c1, "filter4", "desc1", "3 produits", false),
                        UiFilter(c2, "filter5", "desc2", "4 produits", false),
                        UiFilter(c3, "filter6", "desc3", "5 produits", false)
                ), type = CATEGORY)
        )
        val whatWasSelected = listOf(b1, b2, b3) // b1 and b2 do not belong to the new filters !!!

        // When
        val selectedFilters = filters.applySelections(whatWasSelected)

        // Then
        assertThat(selectedFilters).hasSize(2)
        assertThat(selectedFilters[0].filters).withPredicates().contains { it is UiFilter && it.filter == b1 && it.isSelected }
        assertThat(selectedFilters[0].filters).withPredicates().contains { it is UiFilter && it.filter == b2 && it.isSelected }
        assertThat(selectedFilters[0].filters).withPredicates().contains { it is UiFilter && it.filter == b3 && it.isSelected }

    }
}