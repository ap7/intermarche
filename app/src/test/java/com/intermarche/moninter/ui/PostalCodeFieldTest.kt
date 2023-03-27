package com.intermarche.moninter.ui

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.defaultCountry
import com.intermarche.moninter.ui.shared.views.form.Field.PostCodeField
import com.intermarche.moninter.utils.Either
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class PostalCodeFieldTest {

    @Test
    fun should_default_country_postal_code_be_valid() {
        val validPostalCode = if (BuildConfig.FLAVOR == "fr") "12345" else "1234-123"
        Truth.assertThat(PostCodeField { defaultCountry }.validate(validPostalCode, true))
            .isEqualTo(Either(true, 0))
    }

    @Test
    fun should_long_postal_code_be_invalid() {
        val invalidPostalCode = if (BuildConfig.FLAVOR == "fr") "123456" else "1234-1232"

        Truth.assertThat(PostCodeField({ defaultCountry }).validate(invalidPostalCode, true))
            .isEqualTo(Either(false, R.string.signup_error_postcode_default_country))
    }

    @Test
    fun should_short_postal_code_be_invalid() {
        val invalidPostalCode = if (BuildConfig.FLAVOR == "fr") "1236" else "123-1232"
        Truth.assertThat(PostCodeField({ defaultCountry }).validate(invalidPostalCode, true))
            .isEqualTo(Either(false, R.string.signup_error_postcode_default_country))
    }

    @Test
    fun should_alpha_postal_code_be_invalid() {
        val invalidPostalCode = if (BuildConfig.FLAVOR == "fr") "12r45" else "12e3-1232"
        Truth.assertThat(PostCodeField({ defaultCountry }).validate(invalidPostalCode, true))
            .isEqualTo(Either(false, R.string.signup_error_postcode_default_country))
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

private val ANY_COUNTRY = Account.Country("ANY", "Any Country")
