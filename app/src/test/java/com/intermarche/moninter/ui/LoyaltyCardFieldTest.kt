package com.intermarche.moninter.ui

import android.os.Build
import com.google.common.truth.Expect
import com.google.common.truth.Truth
import com.intermarche.moninter.R.string
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.ui.shared.views.form.Field.LoyaltyCardField
import com.intermarche.moninter.utils.Either
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class LoyaltyCardFieldTest {

    @Rule
    @JvmField
    val expect = Expect.create()

    @Test
    fun should_loyalty_card_be_19_digits() {
        Truth.assertThat(
            LoyaltyCardField.validate(
                "1234567891234567891",
                true
            )
        )
            .isEqualTo(Either(true, 0))
    }

    @Test
    fun should_not_be_longer_than_19_characters() {
        Truth.assertThat(
            LoyaltyCardField.validate(
                "12345678912345678912",
                true
            )
        )
            .isEqualTo(Either(false, string.loyalty_form_error_card_format))
    }

    @Test
    fun should_not_be_shorter_than_19_characters() {
        Truth.assertThat(
            LoyaltyCardField.validate(
                "123456789123456789",
                true
            )
        )
            .isEqualTo(Either(false, string.loyalty_form_error_card_format))
    }

    @Test
    fun should_contain_only_digits() {
        Truth.assertThat(
            LoyaltyCardField.validate(
                "123456789123456789z",
                true
            )
        )
            .isEqualTo(Either(false, string.loyalty_form_error_card_format))
    }
}
