package com.intermarche.moninter.domain.product

import com.google.common.truth.Truth
import org.junit.Before
import org.junit.Test

class ProductTest {

    lateinit var data: Data

    @Before
    fun before() {
        data = Data()
    }

    @Test
    fun should_compute_price_for_pu() {
        // Given
        val product = data.product.copy(type = Product.ProductType.PU,
                                        benefits = emptyList())
        // When
        val price = product.computePrice(quantity = 3)
        // When
        Truth.assertThat(price).isEqualTo(22.29)
    }

    @Test
    fun should_compute_price_for_pvi() {
        // Given
        val product = data.product.copy(initialPrice = 7.98,
                                        unitRatio = 1000,
                                        volume = 1000,
                                        type = Product.ProductType.PVI,
                                        minQuantity = 500,
                                        maxQuantity = 5000,
                                        quantityInterval = 200,
                                        benefits = emptyList())
        // When
        val price = product.computePrice(quantity = 700)
        // Then
        Truth.assertThat(price).isEqualTo(5.59)
    }

    @Test(expected = IllegalArgumentException::class)
    fun should_throw_exception_when_wrong_arguments_for_pvi() {
        // When
        val product = data.product.copy(minQuantity = 500,
                                        quantityInterval = 200,
                                        type = Product.ProductType.PVI)
        // Then
        product.computePrice(600)
    }

    @Test
    fun should_price_be_0_when_quantity_is_0() {
        Truth.assertThat(data.product.computePrice(quantity = 0)).isEqualTo(0.0)
    }
}