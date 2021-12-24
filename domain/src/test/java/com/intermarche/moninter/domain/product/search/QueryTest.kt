package com.intermarche.moninter.domain.product.search

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class QueryTest {

    @Test
    fun should_remove_filter_from_list() {
        // given
        val filtersData = Data()
        val filters = filtersData.all
        assertThat(filters.contains(filtersData.filter11)).isTrue()
        assertThat(filters.size).isEqualTo(8)
        // when
        val newFilters = filters.removeFilter(filtersData.filter11)
        // then
        assertThat(newFilters.contains(filtersData.filter11)).isFalse()
        assertThat(newFilters.size).isEqualTo(7)
    }

    @Test
    fun should_do_nothing_if_exotic_filter() {
        // given
        val filtersData = Data()
        val filters = filtersData.all
        assertThat(filters.size).isEqualTo(8)
        // when
        val exoticFilter = Query.Filter("9999", Query.Filter.Type.PROMO, "nom9999", 9999)
        val newFilters = filters.removeFilter(exoticFilter)
        // then
        assertThat(newFilters.size).isEqualTo(8)
    }
}
