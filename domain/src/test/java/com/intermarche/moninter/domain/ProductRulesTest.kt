package com.intermarche.moninter.domain

import com.google.common.truth.Truth
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Test

class ProductRulesTest {

    @Test
    fun should_not_be_available_when_stock_is_zero() {
        // Given
        val product = mock<Product>()
        given(product.stock).willAnswer { 0 }
        // When
        val isAvailable = product.isAvailable
        // Then
        Truth.assertThat(isAvailable).isFalse()
    }

    @Test
    fun should_be_available_when_stock_is_positive() {
        // Given
        val product = mock<Product>()
        given(product.stock).willAnswer { 2 }
        // When
        val isAvailable = product.isAvailable
        // Then
        Truth.assertThat(isAvailable).isTrue()
    }
}
