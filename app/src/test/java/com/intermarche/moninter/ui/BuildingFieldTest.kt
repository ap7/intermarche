package com.intermarche.moninter.ui

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.views.form.Field.BuildingField
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.utils.Either
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class BuildingFieldTest {

    @Test
    fun should_building_be_valid() {
        Truth.assertThat(BuildingField.validate("bâtIm3nt", true))
                .isEqualTo(Either(true, 0))
    }

    @Test
    fun should_long_building_be_invalid() {
        Truth.assertThat(BuildingField.validate("1".repeat(39), true))
                .isEqualTo(Either(false, R.string.signup_error_building))
    }

    @Test
    fun should_exotic_building_be_invalid() {
        Truth.assertThat(BuildingField.validate("#", true))
                .isEqualTo(Either(false, R.string.signup_error_building))
    }
}