package com.intermarche.moninter.ui.checkout

import android.content.Context
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.delivery.Amount
import com.intermarche.moninter.domain.store.delivery.Fee
import com.intermarche.moninter.ui.checkout.payment.PaymentDetailsViewModel
import com.intermarche.moninter.utils.given
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import java.util.Locale

@RunWith(MockitoJUnitRunner::class)
class PaymentDetailsViewModelTest {

    @Mock
    private lateinit var context: Context
    val discountCode = 0.0

    @Before
    fun setUp() {
        Locale.setDefault(Locale.FRANCE)
        given(context.getString(R.string.free)).willReturn("Offert")
    }

    @Test
    fun should_have_no_fees_section_nor_reduction_when_only_cart_price_exists() {
        // Given
        val cartPrice = 25.0
        val fees = emptyList<Fee>()
        val cashback = 0.0

        // When
        val viewModel = PaymentDetailsViewModel(
                cartPrice = cartPrice,
                fees = fees,
                cashbackValue = cashback,
                discountValue = discountCode,
                couponValue = 0.0
        )

        // Then
        assertThat(viewModel.cartTotal).isEqualTo("25,00 €")

        assertThat(viewModel.hasLoyaltyCashback).isFalse()
        assertThat(viewModel.hasReduction).isFalse()

        assertThat(viewModel.hasFees).isFalse()
        assertThat(viewModel.hasDeliveryFees).isFalse()
        assertThat(viewModel.hasPreparationFees).isFalse()
        assertThat(viewModel.hasLiquidFees).isFalse()
        assertThat(viewModel.hasFloorFees).isFalse()

        assertThat(viewModel.totalPrice).isEqualTo(25.0)
        assertThat(viewModel.total).isEqualTo("25,00 €")

        assertThat(viewModel.isValid).isTrue()
    }

    @Test
    fun should_have_fees_section_when_fees_exist() {
        // Given
        val cartPrice = 25.0
        val fees = listOf(
                Fee(Fee.Type.PREPARATION, Amount(3.0, false)),
                Fee(Fee.Type.VOLUME, Amount(0.0, true)),
                Fee(Fee.Type.LOCATION, Amount(0.0, false))
        )
        val cashback = 0.0

        // When
        val viewModel = PaymentDetailsViewModel(
                cartPrice = cartPrice,
                fees = fees,
                cashbackValue = cashback,
                discountValue = discountCode,
                couponValue = 0.0
        )

        // Then
        assertThat(viewModel.cartTotal).isEqualTo("25,00 €")

        assertThat(viewModel.hasLoyaltyCashback).isFalse()
        assertThat(viewModel.hasReduction).isFalse()

        assertThat(viewModel.hasFees).isTrue()
        assertThat(viewModel.hasDeliveryFees).isFalse()

        assertThat(viewModel.hasFloorFees).isTrue()
        assertThat(viewModel.getFloorFeeAmount(context)).isEqualTo("0,00 €")

        assertThat(viewModel.hasPreparationFees).isTrue()
        assertThat(viewModel.getPreparationFeeAmount(context)).isEqualTo("3,00 €")

        assertThat(viewModel.hasLiquidFees).isTrue()
        assertThat(viewModel.getLiquidFeeAmount(context)).isEqualTo("Offert")

        assertThat(viewModel.totalPrice).isEqualTo(28.0)
        assertThat(viewModel.total).isEqualTo("28,00 €")

        assertThat(viewModel.isValid).isTrue()
    }

    @Test
    fun should_have_a_reduction_section_when_cashback_exists() {
        // Given
        val cartPrice = 25.0
        val fees = emptyList<Fee>()
        val cashback = 7.0

        // When
        val viewModel = PaymentDetailsViewModel(
                cartPrice = cartPrice,
                fees = fees,
                cashbackValue = cashback,
                discountValue = discountCode,
                couponValue = 0.0
        )

        // Then
        assertThat(viewModel.cartTotal).isEqualTo("25,00 €")

        assertThat(viewModel.hasLoyaltyCashback).isTrue()
        assertThat(viewModel.loyaltyCashback).isEqualTo("-7 €") // No .00 at the end (explicit rule¯\_(ツ)_/¯)
        assertThat(viewModel.hasReduction).isTrue()

        assertThat(viewModel.hasFees).isFalse()
        assertThat(viewModel.hasDeliveryFees).isFalse()
        assertThat(viewModel.hasPreparationFees).isFalse()
        assertThat(viewModel.hasLiquidFees).isFalse()
        assertThat(viewModel.hasFloorFees).isFalse()

        assertThat(viewModel.totalPrice).isEqualTo(18.0)
        assertThat(viewModel.total).isEqualTo("18,00 €")

        assertThat(viewModel.isValid).isTrue()
    }

    @Test
    fun should_be_invalid_when_amount_is_inferior_to_1eur() {
        // Given
        val cartPrice = 25.0
        val fees = emptyList<Fee>()
        val cashback = 24.1

        // When
        val viewModel = PaymentDetailsViewModel(
                cartPrice = cartPrice,
                fees = fees,
                cashbackValue = cashback,
                discountValue = discountCode,
                couponValue = 0.0
        )

        // Then
        assertThat(viewModel.cartTotal).isEqualTo("25,00 €")

        assertThat(viewModel.hasLoyaltyCashback).isTrue()
        assertThat(viewModel.loyaltyCashback).isEqualTo("-24,10 €")
        assertThat(viewModel.hasReduction).isTrue()

        assertThat(viewModel.hasFees).isFalse()
        assertThat(viewModel.hasDeliveryFees).isFalse()
        assertThat(viewModel.hasPreparationFees).isFalse()
        assertThat(viewModel.hasLiquidFees).isFalse()
        assertThat(viewModel.hasFloorFees).isFalse()

        assertThat(viewModel.total).isEqualTo("0,90 €")

        assertThat(viewModel.isValid).isFalse()
    }

    @Test
    fun should_have_a_reduction_section_when_coupon_exists() {
        // Given
        val cartPrice = 25.0
        val fees = emptyList<Fee>()
        val cashback = 0.0
        val coupon = 12.0

        // When
        val viewModel = PaymentDetailsViewModel(
                cartPrice = cartPrice,
                fees = fees,
                cashbackValue = cashback,
                discountValue = discountCode,
                couponValue = coupon
        )

        // Then
        assertThat(viewModel.cartTotal).isEqualTo("25,00 €")

        assertThat(viewModel.hasReduction).isTrue()

        assertThat(viewModel.hasLoyaltyCashback).isFalse()

        assertThat(viewModel.hasCoupon).isTrue()
        assertThat(viewModel.couponDiscount).isEqualTo("-12 €")

        assertThat(viewModel.hasFees).isFalse()
        assertThat(viewModel.hasDeliveryFees).isFalse()
        assertThat(viewModel.hasPreparationFees).isFalse()
        assertThat(viewModel.hasLiquidFees).isFalse()
        assertThat(viewModel.hasFloorFees).isFalse()

        assertThat(viewModel.totalPrice).isEqualTo(13.0)
        assertThat(viewModel.total).isEqualTo("13,00 €")

        assertThat(viewModel.isValid).isTrue()
    }

    @Test
    fun should_ignore_fee_when_free() {
        //Given
        val cartPrice = 10.0
        val fee = Fee(Fee.Type.DELIVERY, Amount(24.0, true))
        val feeNotFree = Fee(Fee.Type.DELIVERY, Amount(9.0, false))
        val viewModel = PaymentDetailsViewModel(
                cartPrice = cartPrice,
                fees = listOf(fee,feeNotFree),
                cashbackValue = 0.0,
                discountValue = 0.0,
                couponValue = 0.0
        )

        //When
        val totalPrice = viewModel.totalPrice

        //Then
        assertThat(totalPrice).isEqualTo(19.0)
    }

}
