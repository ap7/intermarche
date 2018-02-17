package com.intermarche.moninter.data.network.cart

import com.google.common.truth.Truth
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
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

    private lateinit var syncer: NetworkShoppingCartSyncer
    private lateinit var eventRepository: MemoryShoppingCartEventRepository

    @Before
    fun setUp() {
        ItmSchedulers.init(Schedulers.trampoline(), Schedulers.trampoline(), Schedulers.trampoline(), Schedulers.trampoline())
        eventRepository = MemoryShoppingCartEventRepository()
        syncer = NetworkShoppingCartSyncer(api, eventRepository, CurrentThreadExecutor())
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
        val observer = syncer.observeSynchronizedItems().test()

        // Then
        observer.assertNotComplete()
        observer.assertNoErrors()
        observer.assertValueCount(1)
    }

    @Test
    fun should_new_event_update_cart() {
        // Given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf())
        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> {
                it.onSuccess(ShoppingCartJson(synchronizedItems.lastSynchronizedDateTime.toJson(), listOf()))
            }
        }

        val observer = syncer.observeSynchronizedItems().test()
        // When
        syncer.newShoppingCartEvent(ShoppingCartEvent(event1))
        // Then
        observer.assertNotComplete()
        observer.assertNoErrors()
        observer.assertValueCount(2)
    }

    @Test
    fun should_new_event_do_nothing_when_failure() {
        // Given
        ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf())
        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> { it.onError(Exception()) }
        }

        val observer = syncer.observeSynchronizedItems().test()
        // When
        syncer.newShoppingCartEvent(ShoppingCartEvent(event1))
        // Then
        observer.assertNotComplete()
        observer.assertNoErrors()
        observer.assertNoValues()
    }

    @Test
    fun should_new_event_update_cart_after_failure() {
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

        syncer.observeSynchronizedItems().test()
        syncer.newShoppingCartEvent(ShoppingCartEvent(event1))
        syncer.newShoppingCartEvent(ShoppingCartEvent(event2))

        val observer = syncer.observeSynchronizedItems().test()

        syncer.newShoppingCartEvent(ShoppingCartEvent(event1))

        observer.assertValueCount(2)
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
        syncer.observeSynchronizedItems().test()
        syncer.newShoppingCartEvent(ShoppingCartEvent(event1))

        //when
        val observer = syncer.observeLastSynchronizationResult().firstOrError().test()

        //then
        observer.assertValueCount(1)
        observer.assertValueAt(0) { it == synchronizedItems }
        observer.assertComplete()
    }

    @Test
    fun should_observe_last_cart_snapshot_even_when_empty() {
        //when
        val observer = syncer.observeLastSynchronizationResult().firstOrError().test()

        //then
        observer.assertValueCount(1)
        observer.assertValueAt(0) { it == ShoppingCartSyncer.SynchronizedItems.Empty }
        observer.assertComplete()
    }

    @Test
    fun should_lifecycle_event_trigger_sync() {
        // Given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf())

        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> {
                it.onSuccess(ShoppingCartJson(synchronizedItems.lastSynchronizedDateTime.toJson(), listOf()))
            }
        }
        val observer = syncer.observeSynchronizedItems().test()
        observer.assertValueCount(1)
        //when
        syncer.processLifecycleEvent(AppLifecycleSyncer.Event.ShoppingCartOpening())
        //then
        observer.assertValueCount(2)
        observer.assertNotComplete()
        observer.assertNoErrors()
    }

    @Test
    fun should_a_successful_sync_delete_events_from_database() {
        // Given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf())
        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> {
                it.onSuccess(ShoppingCartJson(synchronizedItems.lastSynchronizedDateTime.toJson(), listOf()))
            }
        }
        syncer.newShoppingCartEvent(ShoppingCartEvent(event1))
        syncer.newShoppingCartEvent(ShoppingCartEvent(event2))
        //when
        syncer.observeSynchronizedItems().test()
        //then
        val events = eventRepository.observePendingEvents().blockingFirst()
        Truth.assertThat(events).isEmpty()
    }

    @Test
    fun should_sign_out_event_trigger_database_flushing_even_when_sync_fail() {
        // Given
        val throwable = Throwable()
        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> { it.onError(throwable) }
        }
        syncer.newShoppingCartEvent(ShoppingCartEvent(event1))
        syncer.newShoppingCartEvent(ShoppingCartEvent(event2))
        syncer.observeSynchronizedItems().test()
        //when
        syncer.processLifecycleEvent(AppLifecycleSyncer.Event.SignOut())
        //then
        val events = eventRepository.observePendingEvents().blockingFirst()
        Truth.assertThat(events).isEmpty()
    }

    @Test
    fun should_a_done_lifecycle_event_not_trigger_sync() {
        //given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf())
        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> {
                it.onSuccess(ShoppingCartJson(synchronizedItems.lastSynchronizedDateTime.toJson(), listOf()))
            }
        }
        val observer = syncer.observeSynchronizedItems().test()
        observer.assertValueCount(1)
        //when
        syncer.processLifecycleEvent(AppLifecycleSyncer.Event.SignIn(isDone = true))
        //then
        observer.assertValueCount(1)
    }

    @Test
    fun should_an_idle_lifecycle_event_not_trigger_sync() {
        //given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf())
        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> {
                it.onSuccess(ShoppingCartJson(synchronizedItems.lastSynchronizedDateTime.toJson(), listOf()))
            }
        }
        val observer = syncer.observeSynchronizedItems().test()
        observer.assertValueCount(1)
        //when
        syncer.processLifecycleEvent(AppLifecycleSyncer.Event.IdleEvent)
        //then
        observer.assertValueCount(1)
    }

    @Test
    fun should_observe_lifecycle_event_result() {
        syncer.observeLifecycleEventResult().test()
                .assertNotComplete()
                .assertNoErrors()
    }

    @Test
    fun should_lifecycle_event_emit_a_done_signal_on_observe_lifecycle_event_result() {
        //given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf())
        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> {
                it.onSuccess(ShoppingCartJson(synchronizedItems.lastSynchronizedDateTime.toJson(), listOf()))
            }
        }
        syncer.observeSynchronizedItems().test()
        val observer = syncer.observeLifecycleEventResult().test()
        //when
        syncer.processLifecycleEvent(AppLifecycleSyncer.Event.SignIn())
        //then
        observer.assertValueCount(2)
    }


    @Test
    fun should_a_done_lifecycle_event_not_emit_a_done_signal() {
        //given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf())
        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> {
                it.onSuccess(ShoppingCartJson(synchronizedItems.lastSynchronizedDateTime.toJson(), listOf()))
            }
        }
        syncer.observeSynchronizedItems().test()
        val observer = syncer.observeLifecycleEventResult().test()
        //when
        syncer.processLifecycleEvent(AppLifecycleSyncer.Event.SignIn(isDone = true))
        //then
        observer.assertValueCount(1)
    }

    @Test
    fun should_an_idle_lifecycle_event_not_emit_a_done_signal() {
        //given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf())
        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> {
                it.onSuccess(ShoppingCartJson(synchronizedItems.lastSynchronizedDateTime.toJson(), listOf()))
            }
        }
        syncer.observeSynchronizedItems().test()
        val observer = syncer.observeLifecycleEventResult().test()
        //when
        syncer.processLifecycleEvent(AppLifecycleSyncer.Event.IdleEvent)
        //then
        observer.assertValueCount(1)
    }

    @Test
    fun should_lifecycle_event_emit_a_done_signal_after_sync_success() {
        //given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(LocalDateTime.now(), listOf())
        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> {
                it.onSuccess(ShoppingCartJson(synchronizedItems.lastSynchronizedDateTime.toJson(), listOf()))
            }
        }
        syncer.observeSynchronizedItems().test()
        val observer = syncer.observeLifecycleEventResult().test()
        //when
        syncer.processLifecycleEvent(AppLifecycleSyncer.Event.SignIn())
        //then
        observer.assertValueCount(2)
                .assertValueAt(1) { it is AppLifecycleSyncer.Event.SignIn && it.isDone }
    }

    @Test
    fun should_lifecycle_event_emit_a_done_signal_after_sync_failure() {
        //given
        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartSynchronizeResponseJson.ShoppingCartJson> { it.onError(Throwable()) }
        }
        syncer.observeSynchronizedItems().test()
        val observer = syncer.observeLifecycleEventResult().test()
        //when
        syncer.processLifecycleEvent(AppLifecycleSyncer.Event.SignIn())
        //then
        observer.assertValueCount(2)
                .assertValueAt(1) { it is AppLifecycleSyncer.Event.SignIn && it.isDone }
    }

    companion object {
        val event1 = Event("id1", "privateData1", 1)
        val event2 = Event("id2", "privateData2", 2)
    }
}


