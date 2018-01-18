package com.intermarche.moninter.ui.shared.views.product.filter

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.search.Query
import org.hamcrest.CoreMatchers.equalTo
import org.hamcrest.MatcherAssert.assertThat
import org.junit.Test

class UiFilterGroupTest {
    @Test
    fun should_get_empty_string_when_no_filter() {
        // Given
        val uiFilterGroup = UiFilterGroup(R.string.search_filter_group_brands, emptyList())

        // When
        val selectedFilters = uiFilterGroup.selectedFilters

        // Then
        assertThat(selectedFilters, equalTo(""))
    }

    @Test
    fun should_get_selected_filters_separated_with_commas_when_multiple_selected() {
        // Given
        val uiFilterGroup = UiFilterGroup(R.string.search_filter_group_brands, listOf(
                UiFilter(filter = Query.Filter(1, Query.Filter.Type.BRAND, "brandFilter", 10), label = "l1", isSelected = true, name = "label1"),
                UiFilter(filter = Query.Filter(2, Query.Filter.Type.CATEGORY, "categoryFilter", 12), label = "l2", isSelected = true, name = "label2")
        ))

        // When
        val selectedFilters = uiFilterGroup.selectedFilters

        // Then
        assertThat(selectedFilters, equalTo("label1, label2"))
    }

    @Test
    fun should_get_one_selected_element_when_other_are_not_selected() {
        // Given
        val uiFilterGroup = UiFilterGroup(R.string.search_filter_group_brands, listOf(
                UiFilter(filter = Query.Filter(1, Query.Filter.Type.BRAND, "brandFilter", 10), label = "l1", isSelected = false, name = "label1"),
                UiFilter(filter = Query.Filter(2, Query.Filter.Type.CATEGORY, "categoryFilter1", 12), label = "l2", isSelected = false, name = "label2"),
                UiFilter(filter = Query.Filter(3, Query.Filter.Type.CATEGORY, "categoryFilter2", 11), label = "l3", isSelected = true, name = "label3")
        ))

        // When
        val selectedFilters = uiFilterGroup.selectedFilters

        // Then
        assertThat(selectedFilters, equalTo("label3"))
    }
}