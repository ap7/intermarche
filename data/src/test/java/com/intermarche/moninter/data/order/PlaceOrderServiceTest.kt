package com.intermarche.moninter.data.order

import com.google.common.truth.Truth
import com.intermarche.moninter.data.cart.LocalShoppingCartRepository
import com.intermarche.moninter.data.network.checkout.CheckoutApi
import com.intermarche.moninter.data.network.store.delivery.OrderResponseJson
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ElementsForSync
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.checkout.OrderPlacement
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyZeroInteractions
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class PlaceOrderServiceTest {

    @Mock private lateinit var checkoutApi: CheckoutApi
    @Mock private lateinit var shoppingCartRepository: LocalShoppingCartRepository
    @Mock private lateinit var cartSyncer: ShoppingCartSyncer

    private val service by lazy { PlaceOrderService(shoppingCartRepository, checkoutApi, cartSyncer, mock()) }

    @Before
    fun setUp() {
        FeatureFlippingLocal.init(mock())
        given(shoppingCartRepository.getAll(ITM)).willReturn(emptyList())
        given(shoppingCartRepository.cartId).willReturn("cartId")
    }

    @Test
    fun should_get_order_recap_when_place_order() {
        // Given
        given(checkoutApi.placeOrder(any())).willReturn(Single.just(orderResponseJson))
        given(shoppingCartRepository.getElementsForSync(true)).willReturn(Single.just(ElementsForSync(mock(), listOf())))

        // When
        val testObserver = service.placeOrder(orderPlacement).test()

        // Then
        Truth.assertThat(testObserver.isTerminated).isTrue()
    }

    @Test
    fun should_clear_the_basket_when_order_was_placed() {
        // Given
        given(checkoutApi.placeOrder(any())).willReturn(Single.just(orderResponseJson))
        given(shoppingCartRepository.getElementsForSync(true)).willReturn(Single.just(ElementsForSync(mock(), listOf())))

        // When
        service.placeOrder(orderPlacement).test()

        // Then
        verify(cartSyncer).clearData(ITM)
    }

    @Test
    fun should_get_order_url_redirection_when_place_order_with_payment() {
        // Given
        given(checkoutApi.placeOrder(any())).willReturn(Single.just(orderResponseJson))
        given(shoppingCartRepository.getElementsForSync(true)).willReturn(Single.just(ElementsForSync(mock(), listOf())))

        // When
        val testObserver = service.placeOrderWithPayment(orderPlacement).test()

        // Then
        Truth.assertThat(testObserver.isTerminated).isTrue()
        verifyZeroInteractions(cartSyncer)
    }

    @Test
    fun should_simply_clear_data_on_syncer_when_order_was_paid() {
        // Given
        given(cartSyncer.clearData(ITM)).willReturn(Completable.complete())

        // When
        val test = service.orderWasPaid().test()

        // Then
        test.assertComplete()
        verify(cartSyncer).clearData(ITM)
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