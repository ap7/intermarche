package com.intermarche.moninter.data.network.product.search

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.product.search.Query
import org.junit.Test

class MappingTest {

    @Test
    fun should_map_order_to_croissant() {
        Truth.assertThat(Query.SortOrder.ASCENDING.toJson()).isEqualTo("CROISSANT")
    }

    @Test
    fun should_map_order_to_decroissant() {
        Truth.assertThat(Query.SortOrder.DESCENDING.toJson()).isEqualTo("DECROISSANT")
    }

    @Test
    fun should_map_criteria_to_favoris() {
        Truth.assertThat(Query.SortCriteria.FAVOURITES.toJson()).isEqualTo("FAVORIS")
    }

    @Test
    fun should_map_criteria_to_pertinencee() {
        Truth.assertThat(Query.SortCriteria.RELEVANCE.toJson()).isEqualTo("PERTINENCE")
    }

    @Test
    fun should_map_criteria_to_prix() {
        Truth.assertThat(Query.SortCriteria.PRICE.toJson()).isEqualTo("PRIX")
    }

    @Test
    fun should_map_criteria_to_prixkg() {
        Truth.assertThat(Query.SortCriteria.PRICE_PER_KILO.toJson()).isEqualTo("PRIXKG")
    }

    @Test
    fun should_map_criteria_to_marque() {
        Truth.assertThat(Query.SortCriteria.BRAND.toJson()).isEqualTo("MARQUE")
    }
}