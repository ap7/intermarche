package com.intermarche.moninter.data.network.checkout

import com.intermarche.moninter.data.network.cart.NetworkShoppingCartSyncer
import com.intermarche.moninter.data.network.cart.toJson
import com.intermarche.moninter.data.network.checkout.CheckoutApi
import com.intermarche.moninter.data.network.checkout.CheckoutRequestJson
import com.intermarche.moninter.data.network.checkout.CheckoutResponseJson
import com.intermarche.moninter.data.network.checkout.NetworkCheckoutRepository
import com.intermarche.moninter.data.network.checkout.OrderResponseJson
import com.intermarche.moninter.data.network.checkout.ShoppingCartJson
import com.intermarche.moninter.data.network.checkout.toJson
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.domain.checkout.OrderRecap
import com.intermarche.moninter.utils.given
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.LocalDateTime

@RunWith(MockitoJUnitRunner::class)
class NetworkCheckoutRepositoryTest {
    private lateinit var checkoutStoreRepository: NetworkCheckoutRepository
    @Mock lateinit var cartSyncer: NetworkShoppingCartSyncer
    @Mock lateinit var checkoutApi: CheckoutApi
    private lateinit var data: Data

    @Before()
    fun before() {
        data = Data()
        checkoutStoreRepository = NetworkCheckoutRepository(checkoutApi = checkoutApi, cartSyncer = cartSyncer)
    }

    @Test
    fun should_use_observed_cart_snapshot_in_delivery_methods_call() {
        //given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf())
        given(cartSyncer.observeLastSynchronizedItems()).willAnswer {
            Observable.just(synchronizedItems)
        }
        given(checkoutApi.getDeliveryMethods(CheckoutRequestJson(ShoppingCartJson(synchronizedItems.toJson(), listOf()), "storeId"))).willAnswer {
            Single.create<CheckoutResponseJson> {
                it.onSuccess(data.json.responseCheckout)
            }
        }
        //when
        val observer = TestObserver<CheckoutMethods>()
        checkoutStoreRepository.getDeliveryMethods("storeId").subscribe(observer)
        //then
        observer.assertValueCount(1)
        observer.assertComplete()
        observer.assertNoErrors()
    }

    @Test
    fun should_use_observed_cart_snapshot_in_placing_order_call() {
        //given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf())
        given(cartSyncer.observeLastSynchronizedItems()).willAnswer {
            Observable.just(synchronizedItems)
        }
        given(checkoutApi.placeOrder(data.domain.orderPlacement.toJson(synchronizedItems.toJson()!!))).willAnswer {
            Single.create<OrderResponseJson> {
                it.onSuccess(data.json.responseOrder)
            }
        }
        //when
        val observer = TestObserver<OrderRecap>()
        checkoutStoreRepository.placeOrder(data.domain.orderPlacement).subscribe(observer)
        //then
        observer.assertValueCount(1)
        observer.assertComplete()
        observer.assertNoErrors()
    }
}