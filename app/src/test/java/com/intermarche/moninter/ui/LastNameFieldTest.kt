package com.intermarche.moninter.ui

import android.os.Build
import com.google.common.truth.Expect
import com.google.common.truth.Truth
import com.intermarche.moninter.R.string
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.ui.shared.views.form.Field.LastNameField
import com.intermarche.moninter.utils.Either
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class LastNameFieldTest {

    @Rule
    @JvmField
    val expect = Expect.create()

    @Test
    fun should_allow_accent() {
        Truth.assertThat(LastNameField.validate("Héléna", true))
            .isEqualTo(Either(true, 0))
    }

    @Test
    fun should_allow_space_and_union() {
        expect.that(LastNameField.validate("Jean-Laurent", true))
            .isEqualTo(Either(true, 0))
        expect.that(LastNameField.validate("Jean Laurent", true))
            .isEqualTo(Either(true, 0))
    }

    @Test
    fun should_not_allow_special_characters() {
        Truth.assertThat(LastNameField.validate("heloo()!@&", true))
            .isEqualTo(Either(false, string.signup_error_lastname))
    }

    @Test
    fun should_not_be_longer_than_32_characters() {
        Truth.assertThat(
            LastNameField.validate(
                "azertyuiopqsdfghjklmwxcvbnazertyui",
                true,
            ),
        )
            .isEqualTo(Either(false, string.signup_error_lastname))
    }
}
