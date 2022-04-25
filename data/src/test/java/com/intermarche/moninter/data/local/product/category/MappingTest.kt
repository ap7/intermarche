package com.intermarche.moninter.data.local.product.category

import com.google.common.truth.Truth
import org.junit.Before
import org.junit.Test

class MappingTest {

    private lateinit var data: Data

    @Before
    fun before() {
        data = Data()
    }

    @Test(expected = NullPointerException::class)
    fun should_throw_exception_when_mapping_json_to_entity_when_category_id_is_null() {
        data.json.category1.copy(categoryId = null).toEntity(0)
    }

    @Test(expected = NullPointerException::class)
    fun should_throw_exception_when_mapping_json_to_entity_when_name_is_null() {
        data.json.category1.copy(name = null).toEntity(0)
    }

    @Test
    fun should_map_json_with_null_values_to_entity() {
        Truth.assertThat(data.json.category3.toEntity(0)).isEqualTo(data.db.category3)
    }

    @Test
    fun should_map_to_entities_when_categories_is_null() {
        // Given
        val categories = listOf(data.json.category3)
        val expected = listOf(data.db.category3)
        // Then
        Truth.assertThat(categories.toEntities(null)).isEqualTo(expected)
    }

    @Test
    fun should_map_to_entities_when_categories_has_shop_id() {
        // Given
        val categories = listOf(data.json.category5)
        val expected = listOf(data.db.category5)
        // Then
        Truth.assertThat(categories.toEntities(null)).isEqualTo(expected)
    }
}
