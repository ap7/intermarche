package com.intermarche.moninter.ui

import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.ui.shared.views.form.Field.SmsOptinField
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.utils.Either
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class SmsOptinFieldTest {

    @Test
    fun should_sms_optin_for_unchecked_be_valid() {
        Truth.assertThat(SmsOptinField("Oui", { FRANCE }, { "0101010101" }).validate("Non", true))
                .isEqualTo(Either(true, 0))
    }

    @Test
    fun should_sms_optin_for_international_be_invalid() {
        Truth.assertThat(SmsOptinField("Oui", { ANY_COUNTRY }, { "0606060606" }).validate("Oui", true))
                .isEqualTo(Either(false, R.string.signup_error_optin_sms))
    }

    @Test
    fun should_sms_optin_for_french_mobile_be_valid() {
        Truth.assertThat(SmsOptinField("Oui", { FRANCE }, { "0606060606" }).validate("Oui", true))
                .isEqualTo(Either(true, 0))
    }

    @Test
    fun should_sms_optin_for_french_not_mobile_be_invalid() {
        Truth.assertThat(SmsOptinField("Oui", { FRANCE }, { "0101010101" }).validate("Oui", true))
                .isEqualTo(Either(false, R.string.signup_error_optin_sms))
    }
}

private val FRANCE = Account.Country("FRA", "France")
private val ANY_COUNTRY = Account.Country("ANY", "Any Country")
