package com.intermarche.moninter.ui

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.views.form.Field.RequiredField
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.utils.Either
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class RequiredFieldTest {

    @Test
    fun should_not_be_valid_if_text_is_empty_and_required() {
        Truth.assertThat(RequiredField.validate("", true))
                .isEqualTo(Either(false, R.string.signup_error_field_required))
    }

    @Test
    fun should_not_be_valid_if_text_is_blank_and_required() {
        Truth.assertThat(RequiredField.validate("        ", true))
                .isEqualTo(Either(false, R.string.signup_error_field_required))
    }

    @Test
    fun should_be_valid_if_text_is_empty_and_not_required() {
        Truth.assertThat(RequiredField.validate("", false))
                .isEqualTo(Either(true, 0))
    }
}