package com.intermarche.moninter.data.network.cart

import com.intermarche.moninter.data.network.cart.MemoryShoppingCartEventRepository
import com.intermarche.moninter.data.network.cart.NetworkShoppingCartSyncer
import com.intermarche.moninter.data.network.cart.ShoppingCartApi
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeRequestJson
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson
import com.intermarche.moninter.data.network.cart.toJson
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository.Event
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer.ShoppingCartEvent
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.network.CurrentThreadExecutor
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import io.reactivex.schedulers.Schedulers
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.LocalDateTime

@RunWith(MockitoJUnitRunner::class)
class NetworkShoppingCartSyncerTest {

    @Mock lateinit var api: ShoppingCartApi

    lateinit var syncer: NetworkShoppingCartSyncer

    @Before
    fun setUp() {
        ItmSchedulers.init(Schedulers.trampoline(), Schedulers.trampoline(), Schedulers.trampoline(), Schedulers.trampoline())
        syncer = NetworkShoppingCartSyncer(api, MemoryShoppingCartEventRepository(), CurrentThreadExecutor())
    }

    @Test
    fun init() {
        // Given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf())
        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> {
                it.onSuccess(ShoppingCartJson(synchronizedItems.lastSynchronizedDateTime.toJson(), listOf()))
            }
        }

        //When
        val observer = TestObserver<Collection<Item>>()
        syncer.observeSynchronizedItems().map { it.items }.subscribe(observer)

        // Then
        observer.assertNotComplete()
        observer.assertNoErrors()
        observer.assertValueCount(1)
    }

    @Test
    fun sendNewEvent_shouldUpdateCart() {
        // Given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf())
        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> {
                it.onSuccess(ShoppingCartJson(synchronizedItems.lastSynchronizedDateTime.toJson(), listOf()))
            }
        }

        val observer = TestObserver<Collection<Item>>()
        syncer.observeSynchronizedItems().map { it.items }.subscribe(observer)
        // When
        syncer.newShoppingCartEvent(ShoppingCartEvent(event1))
        // Then
        observer.assertNotComplete()
        observer.assertNoErrors()
        observer.assertValueCount(2)
    }

    @Test
    fun sendNewEvent_shoudldDoNothingWhenFailure() {
        // Given
        ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf())
        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> { it.onError(Exception()) }
        }

        val observer = TestObserver<Collection<Item>>()
        syncer.observeSynchronizedItems().map { it.items }.subscribe(observer)
        // When
        syncer.newShoppingCartEvent(ShoppingCartEvent(event1))
        // Then
        observer.assertNotComplete()
        observer.assertNoErrors()
        observer.assertNoValues()
    }

    @Test
    fun sendNewEvent_shouldUpdateCartAfterFailure() {
        // Given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf())

        given(api.synchronize(ShoppingCartSynchronizeRequestJson(null, listOf(event1).map { it.toJson() }))).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> { it.onError(Exception()) }
        }

        given(api.synchronize(ShoppingCartSynchronizeRequestJson(null, listOf<Event>().map { it.toJson() }))).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> { it.onError(Exception()) }
        }

        given(api.synchronize(ShoppingCartSynchronizeRequestJson(null, listOf(event1, event2).map { it.toJson() }))).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> {
                it.onSuccess(ShoppingCartJson(synchronizedItems.lastSynchronizedDateTime.toJson(), listOf()))
            }
        }

        val observer = TestObserver<Collection<Item>>()
        syncer.observeSynchronizedItems().map { it.items }.subscribe(observer)
        // When
        syncer.newShoppingCartEvent(ShoppingCartEvent(event1))
        syncer.newShoppingCartEvent(ShoppingCartEvent(event2))
        // Then
        observer.assertValue(synchronizedItems.items)
        observer.assertValueCount(1)
        observer.assertNotComplete()
        observer.assertNoErrors()
    }

    @Test
    fun should_retain_last_synchronized_items_when_new_subscriber() {
        // Given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf())

        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> {
                it.onSuccess(ShoppingCartJson(synchronizedItems.lastSynchronizedDateTime.toJson(), listOf()))
            }
        }

        val observer1 = TestObserver<Collection<Item>>()
        syncer.observeSynchronizedItems().map { it.items }.subscribe(observer1)
        syncer.newShoppingCartEvent(ShoppingCartEvent(event1))
        syncer.newShoppingCartEvent(ShoppingCartEvent(event2))

        val observer2 = TestObserver<Collection<Item>>()
        syncer.observeSynchronizedItems().map { it.items }.subscribe(observer2)

        syncer.newShoppingCartEvent(ShoppingCartEvent(event1))

        observer2.assertValueCount(2)
    }

    @Test
    fun should_observe_last_cart_snapshot() {
        // Given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf())

        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> {
                it.onSuccess(ShoppingCartJson(synchronizedItems.lastSynchronizedDateTime.toJson(), listOf()))
            }
        }
        val observer2 = TestObserver<ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems>()
        syncer.observeSynchronizedItems().subscribe(observer2)
        syncer.newShoppingCartEvent(ShoppingCartEvent(event1))

        //when
        val observer = TestObserver<ShoppingCartSyncer.SynchronizedItems>()
        syncer.observeLastSynchronizationResult().firstOrError().subscribe(observer)

        //then
        observer.assertValueCount(1)
        observer.assertValueAt(0) { it == synchronizedItems }
        observer.assertComplete()
    }

    @Test
    fun should_observe_last_cart_snapshot_even_when_empty() {
        //when
        val observer = TestObserver<ShoppingCartSyncer.SynchronizedItems>()
        syncer.observeLastSynchronizationResult().firstOrError().subscribe(observer)

        //then
        observer.assertValueCount(1)
        observer.assertValueAt(0) { it == ShoppingCartSyncer.SynchronizedItems.Empty }
        observer.assertComplete()
    }

    @Test
    fun trigger_sync_event_should_trigger_synchronization() {
        // Given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf())

        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> {
                it.onSuccess(ShoppingCartJson(synchronizedItems.lastSynchronizedDateTime.toJson(), listOf()))
            }
        }

        val observer = TestObserver<Collection<Item>>()
        syncer.observeSynchronizedItems().map { it.items }.subscribe(observer)
        syncer.sync()

        observer.assertValueCount(2)
        observer.assertNotComplete()
        observer.assertNoErrors()
    }

    companion object {
        val event1 = Event("id1", "privateData1", 1)
        val event2 = Event("id2", "privateData2", 2)
    }
}


