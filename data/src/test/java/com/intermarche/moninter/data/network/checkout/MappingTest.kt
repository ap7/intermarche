package com.intermarche.moninter.data.network.checkout

import com.google.common.truth.Truth
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson
import com.intermarche.moninter.data.network.delivery.DeliveryMethodJson
import com.intermarche.moninter.data.network.delivery.OrderResponseJson
import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.domain.checkout.DeliveryMethod
import com.intermarche.moninter.domain.checkout.OrderPlacement
import com.intermarche.moninter.domain.checkout.OrderRecap
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime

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
    fun should_map_checkout_response_with_all_methods_to_checkout_methods() {
        // Given
        val checkoutMethods = data.json.responseCheckout.copy(shipping = data.json.responseShipping,
                                                              drive24 = data.json.responseDrive24,
                                                              drive = data.json.responseDrive24,
                                                              pickup = data.json.responseShipping)
        val expected = CheckoutMethods(isDiscountActive = true,
                                       isLoyaltyActive = true,
                                       deliveryMethods = mapOf(Store.AccessMode.DRIVE24 to data.domain.drive24Option,
                                                               Store.AccessMode.SHIPPING to data.domain.shippingOption,
                                                               Store.AccessMode.DRIVE to data.domain.drive24Option.copy(accessMode = Store.AccessMode.DRIVE),
                                                               Store.AccessMode.PICKUP to data.domain.shippingOption.copy(accessMode = Store.AccessMode.PICKUP)))
        // Then
        Truth.assertThat(checkoutMethods.toCheckoutMethods()).isEqualTo(expected)
    }

    @Test
    fun should_map_checkout_response_to_empty_delivery_methods() {
        //when
        val checkoutMethods = data.json.responseCheckoutWithZeroDeleiveryOption.toCheckoutMethods()
        //then
        Truth.assertThat(checkoutMethods.deliveryMethods).isEmpty()
    }

    @Test
    fun should_map_checkout_response_with_null_values_to_methods() {
        // Given
        val response = data.json.responseCheckout.copy(isLoyaltyActive = null,
                                                       isDiscountActive = null,
                                                       shipping = null,
                                                       drive = null,
                                                       drive24 = null,
                                                       pickup = null)
        val expected = CheckoutMethods(isDiscountActive = false,
                                       isLoyaltyActive = false,
                                       deliveryMethods = mapOf())
        // Then
        Truth.assertThat(response.toCheckoutMethods()).isEqualTo(expected)
    }

    @Test
    fun should_map_delivery_method_with_null_values() {
        // Given
        val json = DeliveryMethodJson(serviceStatus = null,
                                                                                     volumeFees = null,
                                                                                     locationFees = null,
                                                                                     minAmount = 40.0,
                                                                                     firstDeliveryMsg = null,
                                                                                     smallCartThreshold = null,
                                                                                     bigCartThreshold = null,
                                                                                     smallCartNormalPricing = null,
                                                                                     normalCartNormalPricing = null,
                                                                                     bigCartNormalPricing = null,
                                                                                     smallCartIncreasedPricing = null,
                                                                                     normalCartIncreasedPricing = null,
                                                                                     bigCartIncreasedPricing = null,
                                                                                     smallCartPromoPricing = null,
                                                                                     normalCartPromoPricing = null,
                                                                                     bigCartPromoPricing = null,
                                                                                     hasLocationExtraCost = null,
                                                                                     locationExtraCostAmount = null,
                                                                                     floorType = 1,
                                                                                     hasVolumeExtraCost = null,
                                                                                     volumeExtraCostAmount = null,
                                                                                     daysList = null,
                                                                                     paymentsList = null,
                                                                                     hasMobileParking = null)
        val expected = DeliveryMethod(accessMode = Store.AccessMode.DRIVE24,
                                      serviceStatus = null,
                                      volumeFees = 0.0,
                                      locationFees = 0.0,
                                      minAmount = 40.0,
                                      firstDeliveryMsg = null,
                                      smallCartThreshold = 0,
                                      bigCartThreshold = 0,
                                      smallCartNormalPricing = 0.0,
                                      normalCartNormalPricing = 0.0,
                                      bigCartNormalPricing = 0.0,
                                      smallCartIncreasedPricing = 0.0,
                                      normalCartIncreasedPricing = 0.0,
                                      bigCartIncreasedPricing = 0.0,
                                      smallCartPromoPricing = 0.0,
                                      normalCartPromoPricing = 0.0,
                                      bigCartPromoPricing = 0.0,
                                      hasLocationExtraCost = false,
                                      locationExtraCostAmount = 0.0,
                                      floorType = 1,
                                      hasVolumeExtraCost = false,
                                      volumeExtraCostAmount = 0.0,
                                      daysList = listOf(),
                                      paymentsList = listOf(),
                                      hasMobileParking = false)
        // Then
        Truth.assertThat(json.toDeliveryMethod(Store.AccessMode.DRIVE24)).isEqualTo(expected)
    }

    @Test
    fun should_map_day_with_null_values() {
        // Given
        val json = data.json.day1.copy(timeSlots = null)
        val expected = data.domain.day1.copy(timeSlots = listOf())
        // Then
        Truth.assertThat(json.toDay()).isEqualTo(expected)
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
    fun should_map_payment_option_with_null_values() {
        // Given
        val json = data.json.payment1.copy(isBlockingOrderAmount = null,
                                           maxOrderAmount = null,
                                           isBlockingFirstOrderAmount = null,
                                           maxFirstOrderAmount = null,
                                           isBlockingAlcoholOrderAmount = null,
                                           maxAlcoholOrderAmount = null,
                                           paymentCardList = null)
        val expected = data.domain.payment.copy(isBlockingOrderAmount = false,
                                                maxOrderAmount = 0.0,
                                                isBlockingFirstOrderAmount = false,
                                                maxFirstOrderAmount = 0.0,
                                                isBlockingAlcoholOrderAmount = false,
                                                maxAlcoholOrderAmount = 0.0,
                                                paymentCardList = listOf())
        // Then
        Truth.assertThat(json.toPaymentOption()).isEqualTo(expected)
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
    fun should_map_order_placement_with_null_values_to_request() {
        //given
        val cartSnapshot = mock<LastSynchronizedShoppingCartJson>()
        val shoppingCartJson = ShoppingCartJson(cartSnapshot, listOf())
        val orderRequestExpected = OrderRequestJson(shoppingCartJson,
                                                    storeId = "storeId",
                                                    deliveryInstruction = "instructions",
                                                    slotId = 1234,
                                                    smsInfos = null,
                                                    deliveryMethodId = "DRIVE",
                                                    paymentOptionId = "ALABORNE",
                                                    orderTypeId = "COMMANDE")
        val orderPlacement = data.domain.orderPlacement.copy(smsInfos = null)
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

        Truth.assertThat(timeSlotJson.toTimeSlot(date).start).isEqualTo(ZonedDateTime.of(date, LocalTime.of(0, 0), ZONE_ID_PARIS))
        Truth.assertThat(timeSlotJson.toTimeSlot(date).end).isEqualTo(ZonedDateTime.of(date, LocalTime.of(0, 0), ZONE_ID_PARIS))
    }

    @Test
    fun should_map_time_slot_with_null_values() {
        // Given
        val date = LocalDate.of(2018, 1, 18)
        val timeSlotJson = DeliveryMethodJson.TimeSlotJson(start = null,
                                                           end = null,
                                                           id = 1223,
                                                           fees = null,
                                                           type = null,
                                                           status = "Disponible",
                                                           freeShipping = null)
        val expected = DeliveryMethod.TimeSlot(start = ZonedDateTime.of(LocalDate.of(2018, 1, 18), LocalTime.of(0, 0), ZONE_ID_PARIS),
                                               end = ZonedDateTime.of(LocalDate.of(2018, 1, 18), LocalTime.of(0, 0), ZONE_ID_PARIS),
                                               id = 1223,
                                               fees = 0.0,
                                               type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
                                               status = DeliveryMethod.TimeSlot.Status.UNAVAILABLE,
                                               freeShipping = false)
        // Then
        Truth.assertThat(timeSlotJson.toTimeSlot(date)).isEqualTo(expected)
    }

}