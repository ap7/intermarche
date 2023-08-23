package com.intermarche.moninter.ui.checkout.payment

import android.os.Build
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.checkout.UseItmReductionsUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.system.AndroidResources
import io.reactivex.Observable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.BDDMockito.given
import org.mockito.Mockito
import org.mockito.Mockito.mock
import org.mockito.Mockito.times
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P], qualifiers = "fr-rFR")
class PaymentVouchersViewModelTest {
    lateinit var androidResources: AndroidResources
    lateinit var reductionsUseCase: UseItmReductionsUseCase

    lateinit var viewModel: PaymentVouchersViewModel

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        androidResources = AndroidResources(RuntimeEnvironment.application)
        reductionsUseCase = mock(UseItmReductionsUseCase::class.java)

        given(reductionsUseCase.maxVoucherAmount).willReturn(Observable.just(19.0))
    }

    @Test
    fun should_get_null_amount_and_hide_cell_when_no_coupon_availables() {
        // Given
        val availableAmount = 0.0

        // When
        viewModel = PaymentVouchersViewModel(availableAmount, androidResources, reductionsUseCase)

        // Then
        assertThat(viewModel.isShown).isFalse()
    }

    @Test
    fun should_show_amount_text_and_activate_switch_when_amount_is_available_and_inferior_to_cartAmount() {
        // Given
        val availableAmount = 1.0

        // When
        viewModel = PaymentVouchersViewModel(availableAmount, androidResources, reductionsUseCase)

        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(viewModel.isMinimumWarningShown.get()).isFalse()
        assertThat(
            viewModel.text.get().toString(),
        ).isIn(
            listOf(
                "Utiliser mes bons d'achat\n1 € disponibles",
                "Utilizar os meus vales de compras\n" +
                    "1 € disponíveis",
            ),
        )
        assertThat(viewModel.isSwitchEnabled.get()).isTrue()
    }

    @Test
    fun should_show_amount_text_and_validate_0e_when_switch_is_off() {
        // Given
        val availableAmount = 1.0

        // When
        viewModel = PaymentVouchersViewModel(availableAmount, androidResources, reductionsUseCase)
        viewModel.onChecked(false)

        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(viewModel.isMinimumWarningShown.get()).isFalse()
        assertThat(
            viewModel.text.get().toString(),
        ).isIn(
            listOf(
                "Utiliser mes bons d'achat\n1 € disponibles",
                "Utilizar os meus vales de compras\n" +
                    "1 € disponíveis",
            ),
        )
        assertThat(viewModel.isSwitchEnabled.get()).isTrue()

        val arg1: ArgumentCaptor<Double> = ArgumentCaptor.forClass(Double::class.java)
        val arg2: ArgumentCaptor<Boolean> = ArgumentCaptor.forClass(Boolean::class.java)
        Mockito.verify(reductionsUseCase).setUseVouchers(arg1.capture(), arg2.capture())

        assertFalse(arg2.allValues.last())
    }

    @Test
    fun should_disable_amount_with_explanations_when_it_is_superior_to_maxValue() {
        // Given
        val availableAmount = 19.0

        given(
            reductionsUseCase.setUseVouchers(
                19.0,
                true,
            ),
        ).willThrow(UseItmReductionsUseCase.PaymentTotalMustBePositiveException::class.java)

        // When
        viewModel = PaymentVouchersViewModel(availableAmount, androidResources, reductionsUseCase)
        viewModel.onChecked(true)

        // Then
        assertThat(viewModel.isShown).isTrue()
        assertThat(viewModel.isMinimumWarningShown.get()).isTrue()
        assertThat(viewModel.isSwitchEnabled.get()).isFalse()
        assertThat(
            viewModel.text.get().toString(),
        ).isIn(
            listOf(
                "Utiliser mes bons d'achat\n19 € disponibles",
                "Utilizar os meus vales de compras\n" +
                    "19 € disponíveis",
            ),
        )
    }

    @Test
    fun should_save_amount_when_toggle_switch() {
        // Given
        val availableAmount = 1.0

        // When
        viewModel = PaymentVouchersViewModel(availableAmount, androidResources, reductionsUseCase)
        viewModel.onChecked(true)

        viewModel.onChecked(false)

        // Then
        val arg1: ArgumentCaptor<Double> = ArgumentCaptor.forClass(Double::class.java)
        val arg2: ArgumentCaptor<Boolean> = ArgumentCaptor.forClass(Boolean::class.java)
        Mockito.verify(reductionsUseCase, times(2)).setUseVouchers(arg1.capture(), arg2.capture())

        assertEquals(1.0, arg1.allValues.last(), 0.001)
        assertTrue(arg2.allValues[0])
        assertFalse(arg2.allValues[1])
    }
}
