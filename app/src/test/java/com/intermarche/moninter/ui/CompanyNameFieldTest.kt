package com.intermarche.moninter.ui

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.views.form.Field.CompanyNameField
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.utils.Either
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class CompanyNameFieldTest {

    @Test
    fun should_company_name_be_valid() {
        Truth.assertThat(CompanyNameField.validate("Nom de l'a so-ciété", true))
                .isEqualTo(Either(true, 0))
    }

    @Test
    fun should_long_company_name_be_invalid() {
        Truth.assertThat(CompanyNameField.validate("1".repeat(33), true))
                .isEqualTo(Either(false, R.string.signup_error_company_name))
    }

    @Test
    fun should_exotic_company_name_be_invalid() {
        Truth.assertThat(CompanyNameField.validate("#", true))
                .isEqualTo(Either(false, R.string.signup_error_company_name))
    }
}
