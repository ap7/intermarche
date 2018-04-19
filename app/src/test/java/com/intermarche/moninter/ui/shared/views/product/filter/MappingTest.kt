package com.intermarche.moninter.ui.shared.views.product.filter

import com.google.common.truth.Truth
import org.junit.Before
import org.junit.Test

class MappingTest {

    lateinit var data: Data
    @Before
    fun before() {
        data = Data()
    }

    @Test
    fun should_convert_filter_for_search() {
        val filters = data.domain.all
        val expectedUiFilters = data.ui.allInSearch
        Truth.assertThat(filters.toUiModel(Mode.SEARCH)).isEqualTo(expectedUiFilters)
    }

    @Test
    fun should_convert_filter_for_families() {
        val filters = data.domain.all
        val expectedUiFilters = data.ui.allInFamilies
        Truth.assertThat(filters.toUiModel(Mode.CATEGORY)).isEqualTo(expectedUiFilters)
    }

    @Test
    fun should_clone() {
        // Given
        val filters = data.domain.all.toUiModel(Mode.SEARCH)
        val same = filters.map { it }
        val cloned = same.map { it.clone() }
        // When
        filters.first().filters.first().isSelected = true
        // Then
        Truth.assertThat(filters).isEqualTo(same)
        Truth.assertThat(filters).isNotEqualTo(cloned)
    }
}
