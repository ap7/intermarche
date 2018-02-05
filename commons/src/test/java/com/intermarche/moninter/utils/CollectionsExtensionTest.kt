package com.intermarche.moninter.utils

import com.google.common.truth.Truth
import org.junit.Test

class CollectionsExtensionTest {

    @Test
    fun should_null_value_return_empty_list() {
        val value: Int? = null
        Truth.assertThat(value.toList()).isEqualTo(listOf<Int>())
    }

    @Test
    fun should_not_null_value_return_one_item_list() {
        Truth.assertThat(1.toList()).isEqualTo(listOf(1))
    }

    @Test
    fun should_be_null_or_empty_when_null() {
        val nullList : List<Int>? = null
        Truth.assertThat(nullList.isNullOrEmpty()).isTrue()
    }

    @Test
    fun should_be_null_or_empty_when_empty() {
        val nullList : List<Int>? = emptyList()
        Truth.assertThat(nullList.isNullOrEmpty()).isTrue()
    }

    @Test
    fun should_not_be_null_or_empty_when_1_elt() {
        val nullList : List<Int>? = listOf(1)
        Truth.assertThat(nullList.isNullOrEmpty()).isFalse()
    }
}
