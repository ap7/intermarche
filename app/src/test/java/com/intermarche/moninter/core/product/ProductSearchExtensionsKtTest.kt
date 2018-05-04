package com.intermarche.moninter.core.product

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.BRAND
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.CATEGORY
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilter
import com.intermarche.moninter.ui.shared.views.product.filter.UiFilterGroup
import com.intermarche.moninter.utils.withPredicates
import org.junit.Test

class ProductSearchExtensionsKtTest {

    val b1 = Query.Filter(1, BRAND, "b1", 10)
    val b2 = Query.Filter(2, BRAND, "b2", 11)
    val b3 = Query.Filter(3, BRAND, "b3", 12)
    val c1 = Query.Filter(4, CATEGORY, "c1", 13)
    val c2 = Query.Filter(5, CATEGORY, "c2", 14)
    val c3 = Query.Filter(6, CATEGORY, "c3", 15)

    @Test
    fun should_map_with_selection_keep_filters_when_selected() {
        // Given
        val filters = listOf(
                UiFilterGroup(1, 1, listOf(
                        UiFilter(b1, "filter1", "desc1", "3 produits", false),
                        UiFilter(b2, "filter2", "desc2", "4 produits", false),
                        UiFilter(b3, "filter3", "desc3", "5 produits", false)
                )),
                UiFilterGroup(1, 1, listOf(
                        UiFilter(c1, "filter4", "desc1", "3 produits", false),
                        UiFilter(c2, "filter5", "desc2", "4 produits", false),
                        UiFilter(c3, "filter6", "desc3", "5 produits", false)
                ))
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
                )),
                UiFilterGroup(1, 1, listOf(
                        UiFilter(c1, "filter4", "desc1", "3 produits", false),
                        UiFilter(c2, "filter5", "desc2", "4 produits", false),
                        UiFilter(c3, "filter6", "desc3", "5 produits", false)
                ))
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
}