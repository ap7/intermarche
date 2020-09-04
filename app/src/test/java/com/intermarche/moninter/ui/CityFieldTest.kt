package com.intermarche.moninter.ui

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.views.form.Field.CityField
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.utils.Either
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class CityFieldTest {

    @Test
    fun should_city_be_valid() {
        Truth.assertThat(CityField.validate("viL3", true))
                .isEqualTo(Either(true, 0))
    }

    @Test
    fun should_long_city_be_invalid() {
        Truth.assertThat(CityField.validate("1".repeat(39), true))
                .isEqualTo(Either(false, R.string.signup_error_locality))
    }

    @Test
    fun should_exotic_city_be_invalid() {
        Truth.assertThat(CityField.validate("#", true))
                .isEqualTo(Either(false, R.string.signup_error_locality))
    }
}
