package com.intermarche.moninter.ui

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.R.string
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.ui.shared.views.form.Field.EmailField
import com.intermarche.moninter.utils.Either
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class EmailFieldTest {

    private val validEmails = listOf("email@example.com",
                                     "firstname.lastname@example.com",
                                     "email@subdomain.example.com",
                                     "firstname+lastname@example.com",
                                     "email@123.123.123.123",
                                     "email@[123.123.123.123]",
                                     "1234567890@example.com",
                                     "email@example-one.com",
                                     "_______@example.com",
                                     "email@example.name",
                                     "email@example.museum",
                                     "email@example.co.jp",
                                     "firstname-lastname@example.com")

    private val invalidEmails = listOf("plainaddress",
                                       "#@%^%#$@#$@#.com",
                                       "@example.com",
                                       "Joe Smith <email@example.com>",
                                       "email.example.com",
                                       "email@example@example.com",
                                       ".email@example.com",
                                       "email.@example.com",
                                       "email..email@example.com",
                                       "email@example",
                                       "email@-example.com",
                                       "email@example..com",
                                       "Abc..123@example.com",
                                       "just”not”right@example.com")

    @Test
    fun should_email_be_valid() {
        validEmails.forEach { email ->
            Truth.assertThat(EmailField.validate(email, true)).isEqualTo(Either(true, 0))
        }
    }

    @Test
    fun should_email_be_invalid() {
        invalidEmails.forEach { email ->
            Truth.assertThat(EmailField.validate(email, true)).isEqualTo(Either(false, string.signup_error_invalid_email))
        }
    }
}