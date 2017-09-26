package com.intermarche.moninter.ui.account

import com.google.common.truth.Truth
import com.intermarche.moninter.R.string
import com.intermarche.moninter.ui.account.Field.EmailField
import com.intermarche.moninter.utils.Either
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class EmailFieldTest {

    @Test
    fun should_email_be_valid() {
        Truth.assertThat(EmailField.validate("test@intermarche.com", true)).isEqualTo(Either(true, 0))
    }

    @Test
    fun should_email_be_invalid() {
        Truth.assertThat(EmailField.validate("test@intermarche", true)).isEqualTo(Either(false, string.signup_error_invalid_email))
    }
}