package com.intermarche.moninter.network.checkout

import com.google.common.truth.Truth
import com.intermarche.moninter.data.network.checkout.toCheckoutMethods
import com.intermarche.moninter.data.network.checkout.toPaymentMethod
import com.intermarche.moninter.data.network.checkout.toPaymentType
import com.intermarche.moninter.data.network.checkout.toSlotStatus
import com.intermarche.moninter.data.network.checkout.toSlotType
import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.domain.checkout.DeliveryMethod
import com.intermarche.moninter.domain.store.Store
import org.junit.Before
import org.junit.Test

class MappingTest {

    private lateinit var data: Data

    @Before
    fun before() {
        data = Data()
    }

    @Test
    fun should_map_checkout_response_to_checkout_methods() {
        val checkoutMethods = data.json.responseCheckout.toCheckoutMethods()

        Truth.assertThat(checkoutMethods).isEqualTo(
                CheckoutMethods(isDiscountActive = true,
                                isLoyaltyActive = true,
                                deliveryMethods = mapOf(Store.AccessMode.DRIVE24 to data.domain.drive24Option,
                                                        Store.AccessMode.SHIPPING to data.domain.shippingOption))
        )
    }

    @Test
    fun should_map_checkout_response_to_empty_delivery_methods() {
        //when
        val checkoutMethods = data.json.responseCheckoutWithZeroDeleiveryOption.toCheckoutMethods()
        //then
        Truth.assertThat(checkoutMethods.deliveryMethods).isEmpty()
    }

    @Test
    fun should_map_time_slot_available_status() {
        Truth.assertThat("Disponible".toSlotStatus()).isEqualTo(DeliveryMethod.TimeSlot.Status.AVAILABLE)
    }

    @Test
    fun should_map_time_slot_unavailable_status() {
        Truth.assertThat("Indisponible".toSlotStatus()).isEqualTo(DeliveryMethod.TimeSlot.Status.UNAVAILABLE)
    }

    @Test
    fun should_map_time_slot_full_status() {
        Truth.assertThat("Complet".toSlotStatus()).isEqualTo(DeliveryMethod.TimeSlot.Status.FULL)
    }

    @Test
    fun should_map_time_slot_holiday_status() {
        Truth.assertThat("Ferie".toSlotStatus()).isEqualTo(DeliveryMethod.TimeSlot.Status.HOLIDAY)
    }

    @Test
    fun should_map_time_slot_null_status_to_unavailable() {
        Truth.assertThat(null.toSlotStatus()).isEqualTo(DeliveryMethod.TimeSlot.Status.UNAVAILABLE)
    }

    @Test
    fun should_map_time_slot_exotic_status_to_unavailable() {
        Truth.assertThat("àCadoc".toSlotStatus()).isEqualTo(DeliveryMethod.TimeSlot.Status.UNAVAILABLE)
    }

    @Test
    fun should_map_time_slot_normal_type() {
        Truth.assertThat("PeriodeNormale".toSlotType()).isEqualTo(DeliveryMethod.TimeSlot.PeriodType.NORMAL)
    }

    @Test
    fun should_map_time_slot_increased_type() {
        Truth.assertThat("PeriodeMajoree".toSlotType()).isEqualTo(DeliveryMethod.TimeSlot.PeriodType.INCREASED)
    }

    @Test
    fun should_map_time_slot_promo_type() {
        Truth.assertThat("PeriodePromo".toSlotType()).isEqualTo(DeliveryMethod.TimeSlot.PeriodType.PROMO)
    }

    @Test
    fun should_map_time_slot_null_type_to_normal() {
        Truth.assertThat(null.toSlotType()).isEqualTo(DeliveryMethod.TimeSlot.PeriodType.NORMAL)
    }

    @Test
    fun should_map_time_slot_exotic_type_to_normal() {
        Truth.assertThat("Caradoc".toSlotType()).isEqualTo(DeliveryMethod.TimeSlot.PeriodType.NORMAL)
    }

    @Test
    fun should_map_payment_terminal_type() {
        Truth.assertThat("ALaBorne".toPaymentType()).isEqualTo(DeliveryMethod.PaymentOption.Type.TERMINAL)
    }

    @Test
    fun should_map_payment_online_type() {
        Truth.assertThat("EnLigne".toPaymentType()).isEqualTo(DeliveryMethod.PaymentOption.Type.ONLINE)
    }

    @Test
    fun should_map_payment_pickup_type() {
        Truth.assertThat("ALaReception".toPaymentType()).isEqualTo(DeliveryMethod.PaymentOption.Type.PICKUP)
    }

    @Test
    fun should_map_payment_delivery_type() {
        Truth.assertThat("ALaLivraison".toPaymentType()).isEqualTo(DeliveryMethod.PaymentOption.Type.DELIVERY)
    }

    @Test
    fun should_map_payment_null_type_to_online() {
        Truth.assertThat(null.toPaymentType()).isEqualTo(DeliveryMethod.PaymentOption.Type.ONLINE)
    }

    @Test
    fun should_map_payment_exotic_type_to_online() {
        Truth.assertThat("Caradoc".toPaymentType()).isEqualTo(DeliveryMethod.PaymentOption.Type.ONLINE)
    }


    @Test
    fun should_map_payment_card_method() {
        Truth.assertThat("CB".toPaymentMethod()).isEqualTo(DeliveryMethod.PaymentOption.Method.CARD)
    }

    @Test
    fun should_map_payment_check_method() {
        Truth.assertThat("Cheque".toPaymentMethod()).isEqualTo(DeliveryMethod.PaymentOption.Method.CHECK)
    }

    @Test
    fun should_map_payment_null_method_to_cb() {
        Truth.assertThat(null.toPaymentMethod()).isEqualTo(DeliveryMethod.PaymentOption.Method.CARD)
    }

    @Test
    fun should_map_payment_exotic_method_to_cb() {
        Truth.assertThat("Caradoc".toPaymentMethod()).isEqualTo(DeliveryMethod.PaymentOption.Method.CARD)
    }


}