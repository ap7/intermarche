package com.intermarche.moninter.ui.checkout.payment

import android.os.Build
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.coupon.ComputeAvailableCouponsAmountInteractor
import com.intermarche.moninter.domain.coupon.Coupon
import com.intermarche.moninter.domain.coupon.CouponStatus.UNKNOWN_STATUS
import com.intermarche.moninter.domain.coupon.CouponType.COMMERCIAL_GESTURE
import com.intermarche.moninter.domain.coupon.StoreCoupons
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.now
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class PaymentCouponViewModelTest {

    private val interactor = mock<ComputeAvailableCouponsAmountInteractor>()
    lateinit var resources: AndroidResources
    lateinit var viewModel: PaymentCouponViewModel

    private val coupons = listOf(StoreCoupons("storeId", "storeName", "cityName", "vocation", listOf(
            Coupon(1, 1, 12.0, "", now(), now(), now(), "emitter", "motive", UNKNOWN_STATUS, COMMERCIAL_GESTURE, emptyList())
    ), now()))

    @Before
    fun setUp() {
        resources = AndroidResources(RuntimeEnvironment.application)
        viewModel = PaymentCouponViewModel(interactor, resources, DRIVE, Locale.FRANCE, BehaviorSubject.createDefault(20.0))
        ItmSchedulers.initForTests()
    }

    @Test
    fun should_get_null_amount_and_hide_cell_when_interactor_found_no_coupon() {
        // Given
        given(interactor.getAvailableAmount(any(), eq(coupons))).willReturn(0.0)

        // When
        viewModel.allCoupons = coupons

        // Then
        assertThat(viewModel.isShown.get()).isFalse()
        assertThat(viewModel.validatedAmount.value).isEqualTo(0.0)
    }

    @Test
    fun should_show_amount_text_and_activate_switch_when_amount_is_available_and_inferior_to_cartAmount() {
        // Given
        given(interactor.getAvailableAmount(any(), eq(coupons))).willReturn(1.0)
        viewModel.maxValue = 19.0
        viewModel.isChecked.set(true)

        // When
        viewModel.allCoupons = coupons

        // Then
        assertThat(viewModel.isShown.get()).isTrue()
        assertThat(viewModel.isMinimumWarningShown.get()).isFalse()
        assertThat(viewModel.text.get().toString()).isEqualTo("Utiliser mes bons d'achat\n1 € disponibles")
        assertThat(viewModel.validatedAmount.value).isEqualTo(1.0)
        assertThat(viewModel.isSwitchEnabled.get()).isTrue()
        assertThat(viewModel.isChecked.get()).isTrue()
    }

    @Test
    fun should_show_amount_text_and_validate_0e_when_switch_is_off() {
        // Given
        given(interactor.getAvailableAmount(any(), eq(coupons))).willReturn(1.0)
        viewModel.maxValue = 19.0
        viewModel.isChecked.set(false)

        // When
        viewModel.allCoupons = coupons

        // Then
        assertThat(viewModel.isShown.get()).isTrue()
        assertThat(viewModel.isMinimumWarningShown.get()).isFalse()
        assertThat(viewModel.text.get().toString()).isEqualTo("Utiliser mes bons d'achat\n1 € disponibles")
        assertThat(viewModel.validatedAmount.value).isEqualTo(0.0)
        assertThat(viewModel.isSwitchEnabled.get()).isTrue()
        assertThat(viewModel.isChecked.get()).isFalse()
    }

    @Test
    fun should_disable_amount_with_explanations_when_it_is_superior_to_maxValue() {
        // Given
        given(interactor.getAvailableAmount(any(), eq(coupons))).willReturn(1.0)
        viewModel.maxValue = 1.9
        viewModel.isChecked.set(true)

        // When
        viewModel.allCoupons = coupons

        // Then
        assertThat(viewModel.isShown.get()).isTrue()
        assertThat(viewModel.isMinimumWarningShown.get()).isTrue()
        assertThat(viewModel.isChecked.get()).isFalse()
        assertThat(viewModel.isSwitchEnabled.get()).isFalse()
        assertThat(viewModel.text.get().toString()).isEqualTo("Utiliser mes bons d'achat\n1 € disponibles")
        assertThat(viewModel.validatedAmount.value).isEqualTo(0.0)
    }

    @Test
    fun should_toggle_validatedAmount_when_toggle_switch() {
        // Given
        given(interactor.getAvailableAmount(any(), eq(coupons))).willReturn(1.0)
        viewModel.maxValue = 19.0
        viewModel.isChecked.set(false)
        viewModel.allCoupons = coupons

        // Pre-when
        assertThat(viewModel.validatedAmount.value).isEqualTo(0.0)

        // When-then (toggle1)
        viewModel.isChecked.set(true)
        assertThat(viewModel.validatedAmount.value).isEqualTo(1.0)

        // When-then (toggle2)
        viewModel.isChecked.set(false)
        assertThat(viewModel.validatedAmount.value).isEqualTo(0.0)

    }
}