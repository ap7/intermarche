package com.intermarche.moninter.data.network.checkout

import com.intermarche.moninter.data.network.BadRequestException
import com.intermarche.moninter.data.network.cart.NetworkShoppingCartSyncer
import com.intermarche.moninter.data.network.cart.toJson
import com.intermarche.moninter.data.network.store.delivery.OrderResponseJson
import com.intermarche.moninter.data.network.store.delivery.StoreDeliveryJson
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import io.reactivex.subjects.BehaviorSubject
import okhttp3.ResponseBody
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.LocalDateTime

@RunWith(MockitoJUnitRunner::class)
class NetworkCheckoutRepositoryTest {
    private lateinit var checkoutStoreRepository: NetworkCheckoutRepository
    @Mock private lateinit var cartSyncer: NetworkShoppingCartSyncer
    @Mock private lateinit var checkoutApi: CheckoutApi
    private lateinit var data: Data

    @Before()
    fun before() {
        data = Data()
        checkoutStoreRepository = NetworkCheckoutRepository(checkoutApi = checkoutApi, cartSyncer = cartSyncer)
    }

    @Test
    fun should_use_observed_cart_snapshot_in_delivery_methods_call() {
        //given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(lastSynchronizedDateTime = LocalDateTime.now(),
                                                                                             items = emptyList(),
                                                                                             totalLoyaltyCardBenefit = 1.01,
                                                                                             totalDiscount = 2.02)
        given(cartSyncer.observeLastSynchronizationResult()).willAnswer {
            BehaviorSubject.createDefault(synchronizedItems)
        }
        given(checkoutApi.getDeliveryMethods(CheckoutRequestJson(ShoppingCartJson(synchronizedItems.toJson(), listOf()), "storeId"))).willAnswer {
            Single.create<StoreDeliveryJson> {
                it.onSuccess(data.json.responseCheckout)
            }
        }
        checkoutStoreRepository.getDeliveryMethods("storeId")
                .test()
                .assertValueCount(1)
                .assertComplete()
                .assertNoErrors()
    }

    @Test
    fun should_delivery_methods_succeed_even_when_no_last_synchronized_cart() {
        //given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.Empty
        given(cartSyncer.observeLastSynchronizationResult()).willAnswer {
            BehaviorSubject.createDefault(synchronizedItems)
        }
        given(checkoutApi.getDeliveryMethods(CheckoutRequestJson(ShoppingCartJson(synchronizedItems.toJson(), listOf()), "storeId"))).willAnswer {
            Single.create<StoreDeliveryJson> {
                it.onSuccess(data.json.responseCheckout)
            }
        }
        //when
        val observer = TestObserver<DeliveryMethods>()
        checkoutStoreRepository.getDeliveryMethods("storeId").subscribe(observer)
        //then
        observer.assertValueCount(1)
        observer.assertComplete()
        observer.assertNoErrors()
    }

    @Test
    fun should_delivery_methods_throw_exception_event() {
        //given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.Empty
        given(cartSyncer.observeLastSynchronizationResult()).willAnswer {
            BehaviorSubject.createDefault(synchronizedItems)
        }
        given(checkoutApi.getDeliveryMethods(CheckoutRequestJson(ShoppingCartJson(synchronizedItems.toJson(), listOf()), "storeId"))).willAnswer {
            Single.create<StoreDeliveryJson> {
                it.onError(Exception())
            }
        }
        //then
        checkoutStoreRepository.getDeliveryMethods("storeId")
                .test()
                .assertNoValues()
                .assertNotComplete()
                .assertError(Throwable::class.java)
    }

    @Test
    fun should_use_observed_cart_snapshot_in_placing_order_call() {
        //given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(lastSynchronizedDateTime = LocalDateTime.now(),
                                                                                             items = emptyList(),
                                                                                             totalLoyaltyCardBenefit = 1.01,
                                                                                             totalDiscount = 2.02)
        given(cartSyncer.observeLastSynchronizationResult()).willAnswer {
            BehaviorSubject.createDefault(synchronizedItems)
        }
        given(checkoutApi.placeOrder(data.domain.orderPlacement.toJson(synchronizedItems.toJson()!!))).willAnswer {
            Single.create<OrderResponseJson> {
                it.onSuccess(data.json.responseOrder)
            }
        }
        //when
        checkoutStoreRepository.placeOrder(data.domain.orderPlacement)
                .test()
                //then
                .assertValueCount(1)
                .assertComplete()
                .assertNoErrors()
    }

    @Test
    fun should_handle_exceptions_in_placing_order_call() {
        //given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(lastSynchronizedDateTime = LocalDateTime.now(),
                                                                                             items = emptyList(),
                                                                                             totalLoyaltyCardBenefit = 1.01,
                                                                                             totalDiscount = 2.02)
        given(cartSyncer.observeLastSynchronizationResult()).willAnswer {
            BehaviorSubject.createDefault(synchronizedItems)
        }
        given(checkoutApi.placeOrder(data.domain.orderPlacement.toJson(synchronizedItems.toJson()!!))).willAnswer {
            Single.error<OrderResponseJson>(BadRequestException(ResponseBody.create(null, "")))
        }
        checkoutStoreRepository.placeOrder(data.domain.orderPlacement)
                .test()
                //then
                .assertNoValues()
                .assertNotComplete()
                .assertError(Exception::class.java)
    }

    @Test
    fun should_trigger_sync_on_placing_order_success() {
        //given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(lastSynchronizedDateTime = LocalDateTime.now(),
                                                                                             items = emptyList(),
                                                                                             totalLoyaltyCardBenefit = 1.01,
                                                                                             totalDiscount = 2.02)
        given(cartSyncer.observeLastSynchronizationResult()).willAnswer {
            BehaviorSubject.createDefault(synchronizedItems)
        }
        given(checkoutApi.placeOrder(data.domain.orderPlacement.toJson(synchronizedItems.toJson()!!))).willAnswer {
            Single.create<OrderResponseJson> {
                it.onSuccess(data.json.responseOrder)
            }
        }
        //when
        checkoutStoreRepository.placeOrder(data.domain.orderPlacement)
                .test()
        //then
        then(cartSyncer).should(once()).processLifecycleEvent(any(AppLifecycleSyncer.Event.OrderPlaced()))
    }

    @Test
    fun should_not_trigger_sync_on_placing_order_failure() {
        //given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(lastSynchronizedDateTime = LocalDateTime.now(),
                                                                                             items = emptyList(),
                                                                                             totalLoyaltyCardBenefit = 1.01,
                                                                                             totalDiscount = 2.02)
        given(cartSyncer.observeLastSynchronizationResult()).willAnswer {
            BehaviorSubject.createDefault(synchronizedItems)
        }
        given(checkoutApi.placeOrder(data.domain.orderPlacement.toJson(synchronizedItems.toJson()!!))).willAnswer {
            Single.error<OrderResponseJson>(BadRequestException(ResponseBody.create(null, "")))
        }

        //when
        checkoutStoreRepository.placeOrder(data.domain.orderPlacement).test()

        //then
        then(cartSyncer).should(never()).processLifecycleEvent(any(AppLifecycleSyncer.Event.OrderPlaced()))
    }

    @Test
    fun should_handle_exceptions_in_placing_order_with_payment_call() {
        //given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf(), 2.0, 1.0)
        given(cartSyncer.observeLastSynchronizationResult()).willAnswer {
            BehaviorSubject.createDefault(synchronizedItems)
        }
        given(checkoutApi.placeOrder(data.domain.orderPlacement.toJson(synchronizedItems.toJson()!!))).willAnswer {
            Single.error<OrderResponseJson>(BadRequestException(ResponseBody.create(null, "")))
        }

        //when
        checkoutStoreRepository.placeOrderWithPayment(data.domain.orderPlacement)
                .test()
        //then
        then(cartSyncer).should(never()).processLifecycleEvent(any(AppLifecycleSyncer.Event.OrderPlaced()))
        checkoutStoreRepository.placeOrder(data.domain.orderPlacement)
                .test()
                //then
                .assertNoValues()
                .assertNotComplete()
                .assertError(Exception::class.java)
    }
}