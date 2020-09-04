package com.intermarche.moninter.ui

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.R.string
import com.intermarche.moninter.ui.shared.views.form.Field.EmailField
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.utils.Either
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class EmailFieldTest {

    @Test
    fun should_email_be_valid() {
        Truth.assertThat(EmailField.validate("test@intermarche.com", true)).isEqualTo(Either(true, 0))
    }

    @Test
    fun should_email_be_invalid() {
        Truth.assertThat(EmailField.validate("test@intermarche", true)).isEqualTo(Either(false, string.signup_error_invalid_email))
        Truth.assertThat(EmailField.validate("test.@intermarche", true)).isEqualTo(Either(false, string.signup_error_invalid_email))
    }
}