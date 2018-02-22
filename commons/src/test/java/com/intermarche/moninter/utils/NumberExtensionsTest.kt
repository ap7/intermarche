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
}