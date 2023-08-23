package com.intermarche.moninter.ui.account.sav

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.sav.ContactFormType
import com.intermarche.moninter.domain.sav.Demand
import com.intermarche.moninter.utils.mock
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class AccountContactFormDetailsViewModelTest {

    val viewModel: AccountContactFormDetailsViewModel =
        AccountContactFormDetailsViewModel(
            mock(),
            mock(),
            mock(),
            mock(),
            mock(),
            mock(),
            mock(),
            mock(),
        )

    @Test
    fun test_form_visibility() {
        // Select demand and type
        viewModel.formType.set(ContactFormType("Alpha", listOf()))
        viewModel.demandType.set(Demand("Omega", 1))
        // isDemandFilled controls form visibility -> it should be true : visible
        Truth.assertThat(viewModel.isDemandFilled.get()).isEqualTo(true)
    }

    @Test
    fun test_form_visibility_not_changed() {
        // Select demand and type
        viewModel.formType.set(ContactFormType("Alpha", listOf()))
        viewModel.demandType.set(Demand("Omega", 1))
        // isDemandFilled controls form visibility -> it should be true : visible
        Truth.assertThat(viewModel.isDemandFilled.get()).isEqualTo(true)
        viewModel.formType.set(ContactFormType("Betta", listOf()))
        // isDemandFilled Should not change by changing type
        Truth.assertThat(viewModel.isDemandFilled.get()).isEqualTo(true)
    }
}
