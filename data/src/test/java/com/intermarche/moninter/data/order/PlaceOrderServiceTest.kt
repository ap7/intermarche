package com.intermarche.moninter.data.order

import com.google.common.truth.Truth
import com.intermarche.moninter.data.cart.ElementsForSync
import com.intermarche.moninter.data.cart.LocalShoppingCartRepository
import com.intermarche.moninter.data.network.checkout.CheckoutApi
import com.intermarche.moninter.data.network.store.delivery.OrderResponseJson
import com.intermarche.moninter.domain.checkout.OrderPlacement
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class PlaceOrderServiceTest {

    @Mock private lateinit var checkoutApi: CheckoutApi
    @Mock private lateinit var shoppingCartRepository: LocalShoppingCartRepository

    private val service by lazy { PlaceOrderService(shoppingCartRepository, checkoutApi) }

    @Test
    fun should_get_order_recap_when_place_order() {
        // Given
        given(checkoutApi.placeOrder(any())).willReturn(Single.just(orderResponseJson))
        given(shoppingCartRepository.getElementsForSync()).willReturn(Single.just(ElementsForSync(mock(), listOf(), true)))

        // When
        val testObserver = service.placeOrder(orderPlacement).test()

        // Then
        Truth.assertThat(testObserver.isTerminated).isTrue()
    }

    @Test
    fun should_get_order_url_redirection_when_place_order_with_payment() {
        // Given
        given(checkoutApi.placeOrder(any())).willReturn(Single.just(orderResponseJson))
        given(shoppingCartRepository.getElementsForSync()).willReturn(Single.just(ElementsForSync(mock(), listOf(), true)))

        // When
        val testObserver = service.placeOrderWithPayment(orderPlacement).test()

        // Then
        Truth.assertThat(testObserver.isTerminated).isTrue()
    }
}


val smsInfos = OrderPlacement.SmsInfos(optin = true, phoneNumber = "0712985212")

val orderPlacement = OrderPlacement(storeId = "storeId",
                                    useCoupons = false,
                                    acceptsSubstitution = false,
                                    slotId = 1234,
                                    smsInfos = smsInfos,
                                    usingLoyalty = 0.0,
                                    discountCode = null,
                                    nif = null,
                                    deliveryMethod = "DRIVE",
                                    orderTypeId = "COMMANDE",
                                    paymentType = DeliveryMethod.PaymentOption.Type.TERMINAL)

val orderResponseJson = OrderResponseJson("12345", null)