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
}
