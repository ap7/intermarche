package com.intermarche.moninter.utils

import com.google.common.truth.Truth
import org.junit.Test

class StringExtensionsTest {

    @Test
    fun nullIfEmpty_should_return_null_if_null() {
        val text: CharSequence? = null
        Truth.assertThat(text.nullIfEmpty()).isNull()
    }

    @Test
    fun nullIfEmpty_should_return_null_if_empty() {
        val text: CharSequence? = ""
        Truth.assertThat(text.nullIfEmpty()).isNull()
    }

    @Test
    fun nullIfEmpty_should_return_self_if_defined() {
        val text: CharSequence = "defined"
        Truth.assertThat(text.nullIfEmpty()).isEqualTo("defined")
    }
}
