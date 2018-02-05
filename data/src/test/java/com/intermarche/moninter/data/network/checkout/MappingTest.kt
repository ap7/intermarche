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
}