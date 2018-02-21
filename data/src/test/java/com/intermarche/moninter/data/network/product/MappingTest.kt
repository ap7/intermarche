package com.intermarche.moninter.data.network.product

import com.google.common.truth.Truth
import org.junit.Before
import org.junit.Test

class MappingTest {

    private lateinit var data: Data

    @Before
    fun before() {
        data = Data()
    }

    @Test
    fun should_map_productjson_to_product() {
        Truth.assertThat(data.json.product.toProduct()).isEqualTo(data.domain.product)
    }

    @Test
    fun should_map_productjson_with_0_min_amount_to_product_with_min_quantity_equal_to_pvi_increment() {
        // Given
        val json = data.json.product.copy(minAmount = 0,
                                          pviIncrement = 6)
        val expected = data.domain.product.copy(minQuantity = 6,
                                                quantityInterval = 6)
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_map_productjson_with_null_min_amount_to_product_with_min_quantity_equal_to_pvi_increment() {
        // Given
        val json = data.json.product.copy(minAmount = null,
                                          pviIncrement = 6)
        val expected = data.domain.product.copy(minQuantity = 6,
                                                quantityInterval = 6)
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }
}
