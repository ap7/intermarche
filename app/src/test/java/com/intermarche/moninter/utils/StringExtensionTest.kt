package com.intermarche.moninter.utils

import com.google.common.truth.Expect
import com.google.common.truth.Truth
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(constants = BuildConfig::class, sdk = intArrayOf(21))
class StringExtensionTest {

    @Rule @JvmField val expect = Expect.create()

    @Test
    fun should_email_be_valid() {
        Truth.assertThat("test@intermarche.com".isEmailValid()).isEqualTo(Either(true, 0))
    }

    @Test
    fun should_email_be_invalid() {
        Truth.assertThat("test@intermarche".isEmailValid()).isEqualTo(Either(false, R.string.signup_error_invalid_email))
    }

    @Test
    fun should_email_be_required() {
        Truth.assertThat("".isEmailValid()).isEqualTo(Either(false, R.string.signup_error_field_required))
    }

    @Test
    fun should_email_not_be_required() {
        Truth.assertThat("".isEmailValid(required = false)).isEqualTo(Either(true, 0))
    }

    @Test
    fun should_password_be_required() {
        Truth.assertThat("".isPasswordValid()).isEqualTo(Either(false, R.string.signup_error_field_required))
    }

    @Test
    fun should_password_not_be_required() {
        Truth.assertThat("".isPasswordValid(required = false)).isEqualTo(Either(true, 0))
    }

    @Test
    fun should_password_be_more_than_7_characters() {
        Truth.assertThat("1234567".isPasswordValid()).isEqualTo(Either(false, R.string.signup_error_password_too_short))
    }

    @Test
    fun should_password_be_alphanumeric() {
        expect.withFailureMessage("'1234567890' is not valid").that("1234567890".isPasswordValid()).isEqualTo(Either(true, 0))
        expect.withFailureMessage("'1234567abcded' is not valid").that("1234567abcded".isPasswordValid()).isEqualTo(Either(true, 0))
        expect.withFailureMessage("'abcedfghijkl' is not valid").that("abcedfghijkl".isPasswordValid()).isEqualTo(Either(true, 0))
        expect.withFailureMessage("'ABCDEFabcedfghijkl' is not valid").that("ABCDEFabcedfghijkl".isPasswordValid()).isEqualTo(Either(true, 0))
        expect.withFailureMessage("'abcdefabc_' is valid").that("abcdefabc_".isPasswordValid()).isEqualTo(Either(false, R.string.signup_error_invalid_password))
        expect.withFailureMessage("'abcdefabc$' is valid").that("abcdefabc_".isPasswordValid()).isEqualTo(Either(false, R.string.signup_error_invalid_password))

    }
}