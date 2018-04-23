package com.intermarche.moninter.domain.product

import com.google.common.truth.Truth
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test

class ProductRulesTest {

    lateinit var data: Data

    @Before
    fun before() {
        data = Data()
    }

    @Test
    fun should_not_be_available_when_stock_is_zero_and_managed() {
        // Given
        val product = mock<Product>()
        given(product.stock).willAnswer { 0 }
        given(product.stockFlag).willAnswer { true }
        // When
        val isAvailable = product.isAvailable
        // Then
        Truth.assertThat(isAvailable).isFalse()
    }

    @Test
    fun should_be_available_when_stock_is_positive_and_managed() {
        // Given
        val product = mock<Product>()
        given(product.stock).willAnswer { 2 }
        given(product.stockFlag).willAnswer { true }
        // When
        val isAvailable = product.isAvailable
        // Then
        Truth.assertThat(isAvailable).isTrue()
    }

    @Test
    fun should_be_available_when_stock_is_zero_and_not_managed() {
        // Given
        val product = mock<Product>()
        given(product.stock).willAnswer { 0 }
        given(product.stockFlag).willAnswer { false }
        // When
        val isAvailable = product.isAvailable
        // Then
        Truth.assertThat(isAvailable).isTrue()
    }

    @Test
    fun should_available_when_stock_is_positive_and_not_managed() {
        // Given
        val product = mock<Product>()
        given(product.stock).willAnswer { 2 }
        given(product.stockFlag).willAnswer { false }
        // When
        val isAvailable = product.isAvailable
        // Then
        Truth.assertThat(isAvailable).isTrue()
    }

    @Test
    fun should_compute_discount_equal_0_if_no_discounts() {
        // Given
        val expected = 0.0
        val product = data.puProduct.copy(benefits = emptyList())
        // When
        val discount = product.computeDiscount(3)
        // Then
        Truth.assertThat(discount).isEqualTo(expected)
    }

    @Test
    fun should_compute_discount_equal_compute_discount_from_discount() {
        // Given
        val expected = 18.0
        val product = data.puProduct.copy(benefits = listOf(data.percentageImmediateReduction.copy(amount = 6.0)))
        // When
        val discount = product.computeDiscount(3)
        // Then
        Truth.assertThat(discount).isEqualTo(expected)
    }

    @Test
    fun should_compute_price_with_discount() {
        // Given
        val expected = 42.0
        val product = data.puProduct.copy(initialPrice = 20.0,
                                          benefits = listOf(data.percentageImmediateReduction.copy(amount = 6.0)))
        // When
        val price = product.computePrice(3)
        // Then
        Truth.assertThat(price).isEqualTo(expected)
    }
}
