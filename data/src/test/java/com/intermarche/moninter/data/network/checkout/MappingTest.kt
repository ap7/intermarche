package com.intermarche.moninter.data.network.checkout

import com.google.common.truth.Truth
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson
import com.intermarche.moninter.data.network.checkout.DeliveryMethodJson
import com.intermarche.moninter.data.network.checkout.OrderRequestJson
import com.intermarche.moninter.data.network.checkout.OrderResponseJson
import com.intermarche.moninter.data.network.checkout.ShoppingCartJson
import com.intermarche.moninter.data.network.checkout.toCheckoutMethods
import com.intermarche.moninter.data.network.checkout.toJson
import com.intermarche.moninter.data.network.checkout.toOrderRecap
import com.intermarche.moninter.data.network.checkout.toPaymentMethod
import com.intermarche.moninter.data.network.checkout.toPaymentType
import com.intermarche.moninter.data.network.checkout.toSlotStatus
import com.intermarche.moninter.data.network.checkout.toSlotType
import com.intermarche.moninter.data.network.checkout.toTimeSlot
import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.domain.checkout.DeliveryMethod
import com.intermarche.moninter.domain.checkout.OrderPlacement
import com.intermarche.moninter.domain.checkout.OrderRecap
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import org.threeten.bp.LocalDate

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

    @Test
    fun should_map_order_placement_to_request() {
        //given
        val cartSnapshot = mock<LastSynchronizedShoppingCartJson>()
        val shoppingCartJson = ShoppingCartJson(cartSnapshot, listOf())
        val orderRequestExpected = OrderRequestJson(shoppingCartJson,
                                                    storeId = "storeId",
                                                    deliveryInstruction = "instructions",
                                                    slotId = 1234,
                                                    smsInfos = OrderRequestJson.SmsInfosJson(true, "0712985212"),
                                                    deliveryMethodId = "DRIVE",
                                                    paymentOptionId = "ALABORNE",
                                                    orderTypeId = "COMMANDE")
        val orderPlacement = data.domain.orderPlacement
        //then
        Truth.assertThat(orderPlacement.toJson(cartSnapshot)).isEqualTo(orderRequestExpected)
    }

    @Test
    fun should_map_payment_terminal_type_to_request_json() {
        Truth.assertThat(DeliveryMethod.PaymentOption.Type.TERMINAL.toJson()).isEqualTo("ALABORNE")
    }

    @Test
    fun should_map_payment_pickup_type_to_request_json() {
        Truth.assertThat(DeliveryMethod.PaymentOption.Type.PICKUP.toJson()).isEqualTo("ALARECEPTION")
    }

    @Test
    fun should_map_payment_delivery_type_to_request_json() {
        Truth.assertThat(DeliveryMethod.PaymentOption.Type.DELIVERY.toJson()).isEqualTo("ALALIVRAISON")
    }

    @Test
    fun should_map_payment_online_type_to_request_json() {
        Truth.assertThat(DeliveryMethod.PaymentOption.Type.ONLINE.toJson()).isEqualTo("ENLIGNE")
    }

    @Test
    fun should_map_access_mode_drive_type_to_request_json() {
        Truth.assertThat(Store.AccessMode.DRIVE.toJson()).isEqualTo("DRIVE")
    }

    @Test
    fun should_map_access_mode_pickup_type_to_request_json() {
        Truth.assertThat(Store.AccessMode.PICKUP.toJson()).isEqualTo("DRIVEPIETON")
    }

    @Test
    fun should_map_access_mode_drive24_type_to_request_json() {
        Truth.assertThat(Store.AccessMode.DRIVE24.toJson()).isEqualTo("DRIVE24")
    }

    @Test
    fun should_map_access_mode_shipping_type_to_request_json() {
        Truth.assertThat(Store.AccessMode.SHIPPING.toJson()).isEqualTo("DOMICILE")
    }

    @Test
    fun should_map_sms_info_when_optin_is_true_to_request_json() {
        val smsInfos = OrderPlacement.SmsInfos(true, "0623143381")
        val expectedSmsInfosJson = OrderRequestJson.SmsInfosJson(true, "0623143381")
        Truth.assertThat(smsInfos.toJson()).isEqualTo(expectedSmsInfosJson)
    }

    @Test
    fun should_map_sms_info_when_optin_is_false_to_null() {
        val smsInfos = OrderPlacement.SmsInfos(false, "0623143381")
        Truth.assertThat(smsInfos.toJson()).isNull()
    }

    @Test
    fun should_map_order_reponse_to_order_recap() {
        Truth.assertThat(OrderResponseJson("orderNumber").toOrderRecap()).isEqualTo(OrderRecap("orderNumber"))
    }

    @Test
    fun should_map_null_start_time_slot_json_to_unavailable_status() {
        val date = LocalDate.of(2018, 1, 18)
        val timeSlotJson = DeliveryMethodJson.TimeSlotJson(start = null,
                                                           end = "20:00",
                                                           id = 1223,
                                                           fees = 1.0,
                                                           type = null,
                                                           status = "Disponible",
                                                           freeShipping = false)

        Truth.assertThat(timeSlotJson.toTimeSlot(date).status).isEqualTo(DeliveryMethod.TimeSlot.Status.UNAVAILABLE)
    }

    @Test
    fun should_map_null_end_time_slot_json_to_unavailable_status() {
        val date = LocalDate.of(2018, 1, 18)
        val timeSlotJson = DeliveryMethodJson.TimeSlotJson(start = "08:00",
                                                           end = null,
                                                           id = 1223,
                                                           fees = 1.0,
                                                           type = null,
                                                           status = "Disponible",
                                                           freeShipping = false)

        Truth.assertThat(timeSlotJson.toTimeSlot(date).status).isEqualTo(DeliveryMethod.TimeSlot.Status.UNAVAILABLE)
    }

    @Test
    fun should_map_null_time_slot_json_to_default_00_00_value() {
        val date = LocalDate.of(2018, 1, 18)
        val timeSlotJson = DeliveryMethodJson.TimeSlotJson(start = null,
                                                           end = null,
                                                           id = 1223,
                                                           fees = 1.0,
                                                           type = null,
                                                           status = "Disponible",
                                                           freeShipping = false)

        Truth.assertThat(timeSlotJson.toTimeSlot(date).start).isEqualTo("00:00")
        Truth.assertThat(timeSlotJson.toTimeSlot(date).end).isEqualTo("00:00")
    }


}