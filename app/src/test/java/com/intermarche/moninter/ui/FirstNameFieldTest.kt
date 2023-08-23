package com.intermarche.moninter.ui

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.ui.shared.views.form.Field.FirstNameField
import com.intermarche.moninter.ui.shared.views.form.Field.LastNameField
import com.intermarche.moninter.utils.Either
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class FirstNameFieldTest {

    @Test
    fun should_allow_accent() {
        Truth.assertThat(FirstNameField.validate("Héléna", true))
            .isEqualTo(Either(true, 0))
    }

    @Test
    fun should_allow_space_and_union() {
        Truth.assertThat(LastNameField.validate("Jean-Laurent", true))
            .isEqualTo(Either(true, 0))
        Truth.assertThat(LastNameField.validate("Jean Laurent", true))
            .isEqualTo(Either(true, 0))
    }

    @Test
    fun should_not_allow_special_characters() {
        Truth.assertThat(FirstNameField.validate("heloo()!@&", true))
            .isEqualTo(Either(false, R.string.signup_error_firstname))
    }

    @Test
    fun should_not_be_longer_than_16_characters() {
        Truth.assertThat(
            FirstNameField.validate(
                "azertyuiopqdfghjskjhqkjsqdijuykjqsdqsdqsdqd",
                true,
            ),
        )
            .isEqualTo(Either(false, R.string.signup_error_firstname))
    }
}
