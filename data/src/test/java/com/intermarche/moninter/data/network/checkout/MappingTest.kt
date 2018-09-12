package com.intermarche.moninter.data.network.checkout

import com.google.common.truth.Truth
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson
import com.intermarche.moninter.data.network.store.delivery.OrderResponseJson
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCart.Item.Companion
import com.intermarche.moninter.domain.checkout.OrderPaymentRedirection
import com.intermarche.moninter.domain.checkout.OrderPlacement
import com.intermarche.moninter.domain.checkout.OrderRecap
import com.intermarche.moninter.domain.checkout.OrderRecapWithCartItemSnap
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test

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
                                                    slotId = 1234,
                                                    usingLoyalty = 0.0,
                                                    smsInfos = OrderRequestJson.SmsInfosJson(true, "0712985212"),
                                                    deliveryMethodId = Store.AccessMode.DRIVE.value,
                                                    paymentOptionId = "BORNE",
                                                    orderTypeId = "COMMANDE")
        val orderPlacement = data.domain.orderPlacement
        //then
        Truth.assertThat(orderPlacement.toJson(cartSnapshot)).isEqualTo(orderRequestExpected)
    }

    @Test
    fun should_map_order_placement_coupons_to_request() {
        //given
        val cartSnapshot = mock<LastSynchronizedShoppingCartJson>()
        val shoppingCartJson = ShoppingCartJson(cartSnapshot, listOf())
        val orderRequestExpected = OrderRequestJson(shoppingCartJson,
                                                    storeId = "storeId",
                                                    slotId = 1234,
                                                    usingLoyalty = 0.0,
                                                    smsInfos = OrderRequestJson.SmsInfosJson(true, "0712985212"),
                                                    deliveryMethodId = Store.AccessMode.DRIVE.value,
                                                    paymentOptionId = "BORNE",
                                                    orderTypeId = "COMMANDE",
                                                    useCoupons = true)
        val orderPlacement = data.domain.orderPlacement.copy(useCoupons = true)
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
                                                    slotId = 1234,
                                                    smsInfos = null,
                                                    usingLoyalty = 0.0,
                                                    deliveryMethodId = Store.AccessMode.DRIVE.value,
                                                    paymentOptionId = "BORNE",
                                                    orderTypeId = "COMMANDE")
        val orderPlacement = data.domain.orderPlacement.copy(smsInfos = null)
        //then
        Truth.assertThat(orderPlacement.toJson(cartSnapshot)).isEqualTo(orderRequestExpected)
    }

    @Test
    fun should_map_payment_terminal_type_to_request_json() {
        Truth.assertThat(DeliveryMethod.PaymentOption.Type.TERMINAL.toJson()).isEqualTo("BORNE")
    }

    @Test
    fun should_map_payment_pickup_type_to_request_json() {
        Truth.assertThat(DeliveryMethod.PaymentOption.Type.PICKUP.toJson()).isEqualTo("RECEPTION")
    }

    @Test
    fun should_map_payment_delivery_type_to_request_json() {
        Truth.assertThat(DeliveryMethod.PaymentOption.Type.DELIVERY.toJson()).isEqualTo("LIVRAISON")
    }

    @Test
    fun should_map_payment_online_type_to_request_json() {
        Truth.assertThat(DeliveryMethod.PaymentOption.Type.ONLINE.toJson()).isEqualTo("EN_LIGNE")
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
        val product = com.intermarche.moninter.data.network.product.Data().domain.puProduct
       val cartItem = ShoppingCart.Item.create(product, 12, product.isSubstitutable)
        val items = listOf<Item>(cartItem)
        Truth.assertThat(OrderResponseJson("orderNumber", url = null).toOrderRecap(items)).isEqualTo(OrderRecapWithCartItemSnap("orderNumber", items))
    }

    @Test
    fun should_map_order_reponse_to_order_payment_redirection() {
        val product = com.intermarche.moninter.data.network.product.Data().domain.puProduct
        val cartItem = ShoppingCart.Item.create(product, 12, product.isSubstitutable)
        val items = listOf<Item>(cartItem)
        Truth.assertThat(OrderResponseJson(null, url = "uneurl").toOrderPaymentRedirection(items)).isEqualTo(OrderPaymentRedirection("uneurl", items))
    }
}