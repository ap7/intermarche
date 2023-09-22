package com.intermarche.moninter.ui

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.ui.shared.views.form.Field.AddressField
import com.intermarche.moninter.utils.Either
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class AddressFieldTest {

    @Test
    fun should_address_be_valid() {
        Truth.assertThat(AddressField.validate("àdRe33e", true))
            .isEqualTo(Either(true, 0))
    }

    @Test
    fun should_accept_dot_in_address() {
        Truth.assertThat(AddressField.validate("12 AV. France", true))
            .isEqualTo(Either(true, 0))
    }

    @Test
    fun should_long_address_be_invalid() {
        Truth.assertThat(AddressField.validate("1".repeat(39), true))
            .isEqualTo(Either(false, R.string.signup_error_38_char))
    }

    @Test
    fun should_exotic_address_be_invalid() {
        Truth.assertThat(AddressField.validate("#", true))
            .isEqualTo(Either(false, R.string.signup_error_38_char))
    }

    @Test
    fun should_address_be_valid_when_having_non_secable_spaces() {
        // Given
        val addressWithUnsecableSpaces = "60 RUE DE CHALIGNY" // Has unsecable chars

        // When
        val validated = AddressField.validate(addressWithUnsecableSpaces, true)

        // Then
        Truth.assertThat(validated.value).isTrue()
    }

    @Test
    fun wrong_address_rcu_conformity() {
        val forbiddenchar =
            "^!\\\"#\$%&()*+/:;@<=>?\\_{|}\\]\\[¡¢£¤¥¦§¨©ª«¬-®¯°±²³´¶·¸¹º»¼½¾¿×ØÞß÷øþ"
        forbiddenchar.forEach { char ->
            Truth.assertThat(AddressField.validate(char.toString(), true))
                .isEqualTo(Either(false, R.string.signup_error_38_char))
        }
    }
}
