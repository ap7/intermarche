package com.intermarche.moninter.ui.account

import com.google.common.truth.Expect
import com.google.common.truth.Truth
import com.intermarche.moninter.R.string
import com.intermarche.moninter.data.account.Account.Country
import com.intermarche.moninter.ui.account.Field.EmailField
import com.intermarche.moninter.ui.account.Field.PasswordField
import com.intermarche.moninter.ui.account.Field.PhoneField
import com.intermarche.moninter.utils.Either
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FieldValidationTest {

    @Rule
    @JvmField
    val expect = Expect.create()

    @Test
    fun should_email_be_valid() {
        Truth.assertThat(EmailField.validate("test@intermarche.com", true)).isEqualTo(Either(true, 0))
    }

    @Test
    fun should_email_be_invalid() {
        Truth.assertThat(EmailField.validate("test@intermarche", true)).isEqualTo(Either(false, string.signup_error_invalid_email))
    }

    @Test
    fun should_password_be_more_than_7_characters() {
        Truth.assertThat(PasswordField.validate("1234567", true)).isEqualTo(Either(false, string.signup_error_password_too_short))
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
                .that(PasswordField.validate("abcdefabc_", true)).isEqualTo(Either(false, string.signup_error_invalid_password))
        expect.withFailureMessage("'abcdefabc$' is valid")
                .that(PasswordField.validate("abcdefabc$", true)).isEqualTo(Either(false, string.signup_error_invalid_password))

    }

    @Test
    fun should_phone_be_valid_with_spaces() {
        val phoneField = PhoneField(Country("FRA", ""), false)
        Truth.assertThat(phoneField.validate("01 23 45 67 89     ", true)).isEqualTo(Either(true, 0))
    }

    @Test
    fun should_phone_be_valid_without_spaces() {
        val phoneField = PhoneField(Country("FRA", ""), false)
        Truth.assertThat(phoneField.validate("0123456789", true)).isEqualTo(Either(true, 0))
    }

    @Test
    fun should_phone_must_not_start_with_08_or_00() {
        val phoneField = PhoneField(Country("FRA", ""), false)
        expect.withFailureMessage("Phone number should not start with 08")
                .that(phoneField.validate("0823456789", true)).isEqualTo(Either(false, string.signup_error_invalid_phone))
        expect.withFailureMessage("Phone number should not start with 00")
                .that(phoneField.validate("0023456789", true)).isEqualTo(Either(false, string.signup_error_invalid_phone))
    }
}