package com.intermarche.moninter.utils

import com.google.common.truth.Truth
import org.junit.Test

class CollectionsExtensionsTest {

    @Test
    fun should_empty_list_accumulate_nothing() {
        // Given
        val list = listOf<Int>()
        // When
        val accumulator = list.fold({ Accumulator() }, { acc, item -> acc.add(item) })
        // Then
        Truth.assertThat(accumulator).isNull()
    }

    @Test
    fun should_not_empty_list_accumulate() {
        // Given
        val list = listOf(1, 2, 3)
        // When
        val accumulator = list.fold({ Accumulator() }, { acc, item -> acc.add(item) })
        // Then
        Truth.assertThat(accumulator).isNotNull()
        Truth.assertThat(accumulator!!.value).isEqualTo(6)
    }

    @Test
    fun should_empty_array_accumulate_nothing() {
        // Given
        val array = arrayOf<Int>()
        // When
        val accumulator = array.fold({ Accumulator() }, { acc, item -> acc.add(item) })
        // Then
        Truth.assertThat(accumulator).isNull()
    }

    @Test
    fun should_not_empty_array_accumulate() {
        // Given
        val array = arrayOf(1, 2, 3)
        // When
        val accumulator = array.fold({ Accumulator() }, { acc, item -> acc.add(item) })
        // Then
        Truth.assertThat(accumulator).isNotNull()
        Truth.assertThat(accumulator!!.value).isEqualTo(6)
    }

    @Test
    fun should_null_value_return_empty_list() {
        val value: Int? = null
        Truth.assertThat(value.toList()).isEqualTo(listOf<Int>())
    }

    @Test
    fun should_not_null_value_return_one_item_list() {
        Truth.assertThat(1.toList()).isEqualTo(listOf(1))
    }
}

class Accumulator() {
    var value: Int = 0
        private set

    fun add(value: Int) {
        this.value += value
    }
}