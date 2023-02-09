package com.intermarche.moninter.ui.account.management.discount

import android.os.Build
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.coupon.CouponType.COMMERCIAL_GESTURE
import com.intermarche.moninter.domain.coupon.CouponType.DISCOUNT_CODE
import com.intermarche.moninter.domain.coupon.CouponType.DISCOVER
import com.intermarche.moninter.domain.coupon.CouponType.LOYALTY
import com.intermarche.moninter.domain.coupon.CouponType.ONLINE_PAYMENT_REFUND
import com.intermarche.moninter.domain.coupon.CouponType.REFUND_FEE
import com.intermarche.moninter.domain.coupon.CouponType.REFUND_PRODUCT
import com.intermarche.moninter.domain.coupon.CouponType.SPECIAL_OPERATION
import com.intermarche.moninter.domain.coupon.CouponType.SPONSORSHIP_GODSON
import com.intermarche.moninter.domain.coupon.CouponType.SPONSORSHIP_SPONSOR
import java.util.Locale
import org.junit.Before
import org.junit.Ignore
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class CouponViewModelTest {

    private val context by lazy {
        RuntimeEnvironment.application
    }

    @Before
    fun setUp() {
        Locale.setDefault(Locale.FRANCE)
    }

    @Test
    @Ignore("internal error with new theme")
    fun should_get_offered_wording_when_coupon_was_discover() {
        // Given
        val coupon = coupon(type = DISCOVER)
        val viewModel = CouponViewModel(coupon)

        // When
        val description = viewModel.getDescription(context)

        // Then
        assertThat(description.toString()).startsWith("Offert par votre magasin")
    }

    @Test
    @Ignore("internal error with new theme")
    fun should_get_offered_wording_when_coupon_was_commercial_gesture() {
        // Given
        val coupon = coupon(type = COMMERCIAL_GESTURE)
        val viewModel = CouponViewModel(coupon)

        // When
        val description = viewModel.getDescription(context)

        // Then
        assertThat(description.toString()).startsWith("Offert par votre magasin")
    }

    @Test
    @Ignore("internal error with new theme")
    fun should_get_offered_wording_when_coupon_was_special_operation() {
        // Given
        val coupon = coupon(type = SPECIAL_OPERATION)
        val viewModel = CouponViewModel(coupon)

        // When
        val description = viewModel.getDescription(context)

        // Then
        assertThat(description.toString()).startsWith("Offert par votre magasin")
    }

    @Test
    @Ignore("internal error with new theme")
    fun should_get_fid_wording_when_coupon_was_loyalty() {
        // Given
        val coupon = coupon(type = LOYALTY)
        val viewModel = CouponViewModel(coupon)

        // When
        val description = viewModel.getDescription(context)

        // Then
        assertThat(description.toString()).startsWith("Fidélité")
    }

    @Test
    @Ignore("internal error with new theme")
    fun should_get_refund_wording_when_coupon_was_fee_refund() {
        // Given
        val coupon = coupon(type = REFUND_FEE)
        val viewModel = CouponViewModel(coupon)

        // When
        val description = viewModel.getDescription(context)

        // Then
        assertThat(description.toString()).startsWith("Remboursement")
    }

    @Test
    @Ignore("internal error with new theme")
    fun should_get_refund_wording_when_coupon_was_product_refund() {
        // Given
        val coupon = coupon(type = REFUND_PRODUCT)
        val viewModel = CouponViewModel(coupon)

        // When
        val description = viewModel.getDescription(context)

        // Then
        assertThat(description.toString()).startsWith("Remboursement")
    }

    @Test
    @Ignore("internal error with new theme")
    fun should_get_refund_wording_when_coupon_was_online_refund() {
        // Given
        val coupon = coupon(type = ONLINE_PAYMENT_REFUND)
        val viewModel = CouponViewModel(coupon)

        // When
        val description = viewModel.getDescription(context)

        // Then
        assertThat(description.toString()).startsWith("Remboursement")
    }

    @Test
    @Ignore("internal error with new theme")
    fun should_get_sponsor_wording_when_coupon_was_sponsorship_for_sponsor() {
        // Given
        val coupon = coupon(type = SPONSORSHIP_SPONSOR)
        val viewModel = CouponViewModel(coupon)

        // When
        val description = viewModel.getDescription(context)

        // Then
        assertThat(description.toString()).startsWith("Parrainage")
    }

    @Test
    @Ignore("internal error with new theme")
    fun should_get_sponsor_wording_when_coupon_was_sponsorship_for_godson() {
        // Given
        val coupon = coupon(type = SPONSORSHIP_GODSON)
        val viewModel = CouponViewModel(coupon)

        // When
        val description = viewModel.getDescription(context)

        // Then
        assertThat(description.toString()).startsWith("Parrainage")
    }

    @Test
    @Ignore("internal error with new theme")
    fun should_get_reduction_wording_when_coupon_was_reduction() {
        // Given
        val coupon = coupon(type = DISCOUNT_CODE)
        val viewModel = CouponViewModel(coupon)

        // When
        val description = viewModel.getDescription(context).toString()

        // Then
        assertThat(description.toString()).startsWith("Code de réduction")
    }
}
