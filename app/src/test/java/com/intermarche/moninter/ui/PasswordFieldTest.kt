package com.intermarche.moninter.ui

import android.os.Build
import com.google.common.truth.Expect
import com.google.common.truth.Truth
import com.intermarche.moninter.R.string
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.ui.shared.views.form.Field.PasswordField
import com.intermarche.moninter.utils.Either
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class PasswordFieldTest {

    @Rule
    @JvmField
    val expect = Expect.create()

    @Test
    fun should_password_be_more_than_7_characters() {
        Truth.assertThat(PasswordField.validate("1234567", true))
            .isEqualTo(Either(false, string.signup_error_password_too_short))
    }

    @Test
    fun should_password_be_alphanumeric() {
        expect.withFailureMessage("'1234567890' is not valid")
            .that(PasswordField.validate("1234567890", true)).isEqualTo(Either(true, 0))
        expect.withFailureMessage("'1234567abcded' is not valid")
            .that(PasswordField.validate("1234567abcded", true)).isEqualTo(Either(true, 0))
        expect.withFailureMessage("'abcedfghijkl' is not valid")
            .that(PasswordField.validate("abcedfghijkl", true)).isEqualTo(Either(true, 0))
        expect.withFailureMessage("'ABCDEFabcedfghijkl' is not valid")
            .that(PasswordField.validate("ABCDEFabcedfghijkl", true)).isEqualTo(Either(true, 0))
        expect.withFailureMessage("'abcdefabc_' is valid")
            .that(PasswordField.validate("abcdefabc_", true))
            .isEqualTo(Either(false, string.signup_error_invalid_password))
        expect.withFailureMessage("'abcdefabc$' is valid")
            .that(PasswordField.validate("abcdefabc$", true))
            .isEqualTo(Either(false, string.signup_error_invalid_password))
    }
}
