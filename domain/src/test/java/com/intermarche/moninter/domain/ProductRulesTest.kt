package com.intermarche.moninter.domain

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Test

class ProductRulesTest {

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
    fun should_be_available_when_stock_is_null_and_managed() {
        // Given
        val product = mock<Product>()
        given(product.stock).willAnswer { null }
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
}
