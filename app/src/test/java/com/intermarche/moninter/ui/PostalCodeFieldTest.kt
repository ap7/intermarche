package com.intermarche.moninter.ui

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.ui.shared.views.form.Field.PostCodeField
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.utils.Either
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class PostalCodeFieldTest {

    @Test
    fun should_french_postal_code_be_valid() {
        Truth.assertThat(PostCodeField({ FRANCE }).validate("12345", true))
                .isEqualTo(Either(true, 0))
    }

    @Test
    fun should_french_long_postal_code_be_invalid() {
        Truth.assertThat(PostCodeField({ FRANCE }).validate("123456", true))
                .isEqualTo(Either(false, R.string.signup_error_postcode_french))
    }

    @Test
    fun should_french_short_postal_code_be_invalid() {
        Truth.assertThat(PostCodeField({ FRANCE }).validate("1234", true))
                .isEqualTo(Either(false, R.string.signup_error_postcode_french))
    }

    @Test
    fun should_french_alpha_postal_code_be_invalid() {
        Truth.assertThat(PostCodeField({ FRANCE }).validate("12r45", true))
                .isEqualTo(Either(false, R.string.signup_error_postcode_french))
    }

    @Test
    fun should_international_postal_code_be_valid() {
        Truth.assertThat(PostCodeField({ ANY_COUNTRY }).validate("12e345", true))
                .isEqualTo(Either(true, 0))
    }

    @Test
    fun should_international_short_postal_code_be_valid() {
        Truth.assertThat(PostCodeField({ ANY_COUNTRY }).validate("1", true))
                .isEqualTo(Either(true, 0))
    }

    @Test
    fun should_international_long_postal_code_be_invalid() {
        Truth.assertThat(PostCodeField({ ANY_COUNTRY }).validate("12345678910", true))
                .isEqualTo(Either(false, R.string.signup_error_postcode_international))
    }

    @Test
    fun should_international_exotic_postal_code_be_invalid() {
        Truth.assertThat(PostCodeField({ ANY_COUNTRY }).validate("&ééyt#r", true))
                .isEqualTo(Either(false, R.string.signup_error_postcode_international))
    }
}

private val FRANCE = Account.Country("FRA", "France")
private val ANY_COUNTRY = Account.Country("ANY", "Any Country")