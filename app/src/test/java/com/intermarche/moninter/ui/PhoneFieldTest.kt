package com.intermarche.moninter.ui

import android.os.Build
import com.google.common.truth.Expect
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneField
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneType.ANY
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneType.HOME
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneType.MOBILE
import com.intermarche.moninter.utils.BuildConfig
import com.intermarche.moninter.utils.Either
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class PhoneFieldTest {

    @Rule
    @JvmField
    val expect = Expect.create()

    @Test
    fun should_be_valid_with_spaces_when_starting_with_01_and_HOME() {
        val phoneField = PhoneField(HOME, { Country("FRA", "") })
        Truth.assertThat(phoneField.validate("01 23 45 67 89     ", true))
            .isEqualTo(Either(false, R.string.signup_error_invalid_phone_france))
    }

    @Test
    fun should_be_valid_with_spaces_when_starting_with_01_and_ANY() {
        val phoneField = PhoneField(ANY, { Country("FRA", "") })
        Truth.assertThat(phoneField.validate("01 23 45 67 89     ", true))
            .isEqualTo(Either(false, R.string.signup_error_invalid_phone_france))
    }

    @Test
    fun should_be_valid_with_spaces() {
        val phoneField = PhoneField(ANY, { Country("FRA", "") })
        Truth.assertThat(phoneField.validate("01 23 45 67 89     ", true))
            .isEqualTo(Either(false, R.string.signup_error_invalid_phone_france))
    }

    @Test
    fun should_be_valid_without_spaces() {
        val phoneField = PhoneField(ANY, { Country("FRA", "") })
        Truth.assertThat(phoneField.validate("0123456789", true)).isEqualTo(Either(true, 0))
    }

    @Test
    fun should_be_valid_only_if_mobile() {
        val phoneField = PhoneField(MOBILE, { Country("FRA", "") })
        expect.withFailureMessage("'0612345789' is valid")
            .that(phoneField.validate("0612345789", true)).isEqualTo(Either(true, 0))
        expect.withFailureMessage("'0712345689' is valid")
            .that(phoneField.validate("0712345689", true)).isEqualTo(Either(true, 0))
        expect.withFailureMessage("'0112345789' is not mobile")
            .that(phoneField.validate("0112345789", true))
            .isEqualTo(Either(false, R.string.signup_error_invalid_phone_france))
    }

    @Test
    fun should_not_start_with_08_or_00() {
        val phoneField = PhoneField(ANY, { Country("FRA", "") })
        expect.withFailureMessage("Phone number should not start with 08")
            .that(phoneField.validate("0823456789", true))
            .isEqualTo(Either(false, string.signup_error_invalid_phone_france))
        expect.withFailureMessage("Phone number should not start with 00")
            .that(phoneField.validate("0023456789", true))
            .isEqualTo(Either(false, string.signup_error_invalid_phone_france))
    }

    @Test
    fun should_be_valid_foreign_fr() {
        if (BuildConfig.FLAVOR == "pt") {
            assert(true)
        } else {
            val phoneField = PhoneField(ANY, { Country("USA", "") })
            Truth.assertThat(phoneField.validate("0012345551234", true)).isEqualTo(Either(true, 0))
        }
    }

    @Test
    fun should_be_valid_foreign_pt() {
        if (BuildConfig.FLAVOR == "fr") {
            assert(true)
        } else {
            val phoneField = PhoneField(ANY, { Country("USA", "") })
            Truth.assertThat(phoneField.validate("+12345551234", true)).isEqualTo(Either(true, 0))
            Truth.assertThat(phoneField.validate("0012345551234", true)).isEqualTo(Either(true, 0))
        }
    }

    @Test
    fun should_be_too_long_even_for_foreign() {
        val phoneField = PhoneField(ANY, { Country("USA", "") })
        expect.withFailureMessage("Phone number should not contain more than 20 numbers")
            .that(phoneField.validate("002345678919199118189", true))
            .isEqualTo(Either(false, string.signup_error_invalid_phone_international))
    }

    @Test
    fun should_not_be_valid_with_french_prefix_for_rcu() {
        val phoneField = PhoneField(ANY, { Country("FRA", "") })
        Truth.assertThat(phoneField.validate("+330123456789", true))
            .isEqualTo(Either(false, string.signup_error_invalid_phone_france))
    }

    @Test
    fun should_not_be_valid_with_french_prefix2_for_rcu() {
        val phoneField = PhoneField(ANY, { Country("FRA", "") })
        Truth.assertThat(phoneField.validate("00330123456789", true))
            .isEqualTo(Either(false, string.signup_error_invalid_phone_france))
    }
}
