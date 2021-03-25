package com.intermarche.moninter.ui.checkout

import android.os.Build
import android.widget.CompoundButton
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel
import com.intermarche.moninter.ui.checkout.payment.TermsOfServiceViewModel
import com.intermarche.moninter.utils.mock
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class TermsOfServiceViewModelTest {
    @Mock private lateinit var userProfile: UserProfile
    @Mock private lateinit var paymentViewModel: PaymentViewModel

    private lateinit var viewModel: TermsOfServiceViewModel

    @Before
    fun setUp() {
        MockitoAnnotations.initMocks(this)
        viewModel = TermsOfServiceViewModel(paymentViewModel, userProfile, true, true, {})
    }

    @Test
    fun should_validate_terms_of_service_when_checked() {
        // given
        viewModel.isTosChecked.value = true

        // when
        val isValid = viewModel.validateTos()

        // then
        Assert.assertTrue(isValid)
        Assert.assertFalse(viewModel.hasTosError.get())
    }

    @Test
    fun should_not_validate_terms_of_service_when_unchecked() {
        // given
        viewModel.isTosChecked.value = false

        // when
        val isValid = viewModel.validateTos()

        // then
        Assert.assertFalse(isValid)
        Assert.assertTrue(viewModel.hasTosError.get())
    }

    @Test
    fun should_scroll_to_payment_method_when_checked() {
        // given
        // When
        viewModel.onCheckedChanged(mock<CompoundButton>(), true)

        // Then
        verify(paymentViewModel).scrollToPaymentMethod()
    }
}
