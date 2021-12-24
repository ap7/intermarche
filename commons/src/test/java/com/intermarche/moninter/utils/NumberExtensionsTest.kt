package com.intermarche.moninter.utils

import com.google.common.truth.Truth
import org.junit.Test

class NumberExtensionsTest {

    @Test
    fun should_double_with_decimal_not_be_int() {
        Truth.assertThat(2.3.isInt()).isFalse()
    }

    @Test
    fun should_double_without_decimal_be_int() {
        Truth.assertThat(2.0.isInt()).isTrue()
    }

    @Test
    fun should_null_not_be_less_than_other() {
        Truth.assertThat(null.isLessThan(4)).isFalse()
    }

    @Test
    fun should_2_be_less_than_4() {
        Truth.assertThat(2.isLessThan(4)).isTrue()
    }

    @Test
    fun should_4_not_be_less_than_2() {
        Truth.assertThat(4.isLessThan(2)).isFalse()
    }
}
