package com.intermarche.moninter.data.network.cart

import com.google.common.truth.Truth
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository.Event
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer.ShoppingCartEvent
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.network.CurrentThreadExecutor
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import io.reactivex.Completable
import io.reactivex.Single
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

    private val successResponse = Single.create<ShoppingCartJson> {
        it.onSuccess(ShoppingCartJson(LocalDateTime.now().toJson(),
                                      emptyList(),
                                      ShoppingCartJson.ValorizationJson(totalDiscount = 2.02,
                                                                        totalDiscountStatus = "SUCCESS",
                                                                        totalLoyaltyCardBenefit = 1.01,
                                                                        totalLoyaltyCardBenefitStatus = "SUCCESS"),
                                      acceptsSubstitution = null))
    }
    private val errorSignal = Single.create<ShoppingCartJson> { it.onError(Exception()) }


    @Before
    fun setUp() {
        ItmSchedulers.init(Schedulers.trampoline(), Schedulers.trampoline(), Schedulers.trampoline(), Schedulers.trampoline())
        eventRepository = MemoryShoppingCartEventRepository()
        syncer = NetworkShoppingCartSyncer(api, eventRepository, CurrentThreadExecutor())
    }

    @Test
    fun init() {
        // Given
        given(api.synchronize(any())).willAnswer { successResponse }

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
        given(api.synchronize(any())).willAnswer { successResponse }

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
        given(api.synchronize(any())).willAnswer { errorSignal }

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
        val synchronizedItems = FilledSynchronizedItems(lastSynchronizedDateTime = LocalDateTime.now(),
                                                        items = listOf(),
                                                        totalLoyaltyCardBenefit = 1.01,
                                                        totalDiscount = 2.02,
                                                        acceptsSubstitution = null)

        given(api.synchronize(any()))
                .willAnswer { errorSignal }

        given(api.synchronize(ShoppingCartSynchronizeRequestJson(null,
                                                                 listOf(event1, event2).map { it.toJson() },
                                                                 true)))
                .willAnswer { successResponse }

        val observer = syncer.observeSynchronizedItems().map { it.items }.test()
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
        given(api.synchronize(any())).willAnswer { successResponse }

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
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(lastSynchronizedDateTime = LocalDateTime.now(),
                                                                                             items = listOf(),
                                                                                             totalLoyaltyCardBenefit = 1.01,
                                                                                             totalDiscount = 2.02,
                                                                                             acceptsSubstitution = null)

        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartJson> {
                it.onSuccess(ShoppingCartJson(synchronizedItems.lastSynchronizedDateTime.toJson(),
                                              listOf(),
                                              ShoppingCartJson.ValorizationJson(totalDiscount = 2.02,
                                                                                totalDiscountStatus = "SUCCESS",
                                                                                totalLoyaltyCardBenefit = 1.01,
                                                                                totalLoyaltyCardBenefitStatus = "SUCCESS"),
                                              acceptsSubstitution = null))
            }
        }
        syncer.observeSynchronizedItems().test()
        syncer.newShoppingCartEvent(ShoppingCartEvent(event1))

        //when
        val observer = syncer.observeSynchronizedItems().test()

        //then
        observer.assertValueCount(1)
        observer.assertValueAt(0) { it == synchronizedItems }
        observer.assertNotComplete()
    }

    @Test
    fun should_lifecycle_event_trigger_sync() {
        // Given
        given(api.synchronize(any())).willAnswer { successResponse }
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
    fun should_store_updated_event_trigger_sync() {
        // Given
        given(api.synchronize(any())).willAnswer { successResponse }
        val observer = syncer.observeSynchronizedItems().test()
        observer.assertValueCount(1)
        //when
        syncer.processLifecycleEvent(AppLifecycleSyncer.Event.StoreUpdated())
        //then
        observer.assertValueCount(2)
        observer.assertNotComplete()
        observer.assertNoErrors()
    }

    @Test
    fun should_a_successful_sync_flush_event_repository() {
        // Given
        given(api.synchronize(any())).willAnswer { successResponse }
        syncer.newShoppingCartEvent(ShoppingCartEvent(event1))
        syncer.newShoppingCartEvent(ShoppingCartEvent(event2))
        //when
        syncer.observeSynchronizedItems().test()
        //then
        val events = eventRepository.observePendingEvents().blockingFirst()
        Truth.assertThat(events).isEmpty()
    }

    @Test
    fun should_sign_out_event_flush_event_repository_when_sync_fail() {
        // Given
        given(api.synchronize(any())).willAnswer { errorSignal }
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
    fun should_sign_out_event_flush_last_cart_snapshot() {
        // Given
        val synchronizedItems = ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems(lastSynchronizedDateTime = LocalDateTime.now(),
                                                                                             items = emptyList(),
                                                                                             totalLoyaltyCardBenefit = 1.01,
                                                                                             totalDiscount = 2.02,
                                                                                             acceptsSubstitution = null)
        given(api.synchronize(any())).willAnswer {
            Single.create<ShoppingCartJson> {
                it.onSuccess(ShoppingCartJson(synchronizedItems.lastSynchronizedDateTime.toJson(),
                                              listOf(),
                                              ShoppingCartJson.ValorizationJson(totalDiscount = 2.02,
                                                                                totalDiscountStatus = "SUCCESS",
                                                                                totalLoyaltyCardBenefit = 1.01,
                                                                                totalLoyaltyCardBenefitStatus = "SUCCESS"),
                                              acceptsSubstitution = null))
            }
        }

        syncer.newShoppingCartEvent(ShoppingCartEvent(event1))
        syncer.observeSynchronizedItems().test()
        val observer = syncer.synchronizedItemsSubject.test()

        //when
        syncer.processLifecycleEvent(AppLifecycleSyncer.Event.SignOut())

        //then
        observer.assertValueCount(3)
        observer.assertValueAt(0) { it == synchronizedItems } // triggered by event 1
        observer.assertValueAt(1) { it == synchronizedItems } // triggered by sign out event
        observer.assertValueAt(2) { it == ShoppingCartSyncer.SynchronizedItems.Empty } // flushing last synchronized cart after sign out
    }

    @Test
    fun should_an_idle_lifecycle_event_not_trigger_sync() {
        //given
        given(api.synchronize(any())).willAnswer { successResponse }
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
        given(api.synchronize(any())).willAnswer { successResponse }
        syncer.observeSynchronizedItems().test()
        val observer = syncer.observeLifecycleEventResult().test()
        //when
        syncer.processLifecycleEvent(AppLifecycleSyncer.Event.SignIn())
        //then
        observer.assertValueCount(1)
                .assertValue { it is AppLifecycleSyncer.Event.SignIn }
                .assertValue { it.isDone }
    }

    @Test
    fun should_an_idle_lifecycle_event_not_emit_a_done_signal() {
        //given
        given(api.synchronize(any())).willAnswer { successResponse }
        syncer.observeSynchronizedItems().test()
        val observer = syncer.observeLifecycleEventResult().test()
        //when
        syncer.processLifecycleEvent(AppLifecycleSyncer.Event.IdleEvent)
        //then
        observer.assertValueCount(0)
    }

    @Test
    fun should_lifecycle_event_emit_a_done_signal_after_sync_success() {
        //given
        given(api.synchronize(any())).willAnswer { successResponse }
        syncer.observeSynchronizedItems().test()
        val observer = syncer.observeLifecycleEventResult().test()
        //when
        syncer.processLifecycleEvent(AppLifecycleSyncer.Event.SignIn())
        //then
        observer.assertValueCount(1)
                .assertValue { it is AppLifecycleSyncer.Event.SignIn && it.isDone }
    }

    @Test
    fun should_lifecycle_event_emit_a_done_signal_after_sync_failure() {
        //given
        given(api.synchronize(any())).willAnswer { errorSignal }
        syncer.observeSynchronizedItems().test()
        val observer = syncer.observeLifecycleEventResult().test()
        //when
        syncer.processLifecycleEvent(AppLifecycleSyncer.Event.SignIn())
        //then
        observer.assertValueCount(1)
                .assertValue { it is AppLifecycleSyncer.Event.SignIn && it.isDone }
    }

    @Test
    fun should_valorize_when_opening_shopping_cart_screen() {
        //given
        val date = LocalDateTime.now().toJson()
        given(api.synchronize(ShoppingCartSynchronizeRequestJson(null,
                                                                 emptyList(),
                                                                 false)))
                .willAnswer {
                    Single.create<ShoppingCartJson> {
                        it.onSuccess(ShoppingCartJson(date,
                                                      emptyList(),
                                                      null,
                                                      null))
                    }
                }
        given(api.synchronize(ShoppingCartSynchronizeRequestJson(LastSynchronizedShoppingCartJson(date, emptyList()),
                                                                 emptyList(),
                                                                 true)))
                .willAnswer { successResponse }
        val observer = syncer.observeSynchronizedItems().test()
        observer.assertValueCount(1)
        //when
        syncer.processLifecycleEvent(AppLifecycleSyncer.Event.ShoppingCartOpening())
        //then
        observer.assertValueCount(2)
                .assertValueAt(1) { synchronizedItems ->
                    synchronizedItems.totalLoyaltyCardBenefit == 1.01 && synchronizedItems.totalDiscount == 2.02
                }
    }

    @Test
    fun should_not_valorize_when_sign_out() {
        //given
        val date = LocalDateTime.now().toJson()
        given(api.synchronize(ShoppingCartSynchronizeRequestJson(null,
                                                                 emptyList(),
                                                                 false)))
                .willAnswer {
                    Single.create<ShoppingCartJson> {
                        it.onSuccess(ShoppingCartJson(date,
                                                      emptyList(),
                                                      null,
                                                      null))
                    }
                }
        given(api.synchronize(ShoppingCartSynchronizeRequestJson(LastSynchronizedShoppingCartJson(date, emptyList()),
                                                                 emptyList(),
                                                                 false)))
                .willAnswer {
                    Single.create<ShoppingCartJson> {
                        it.onSuccess(ShoppingCartJson(date,
                                                      emptyList(),
                                                      null,
                                                      null))
                    }
                }
        val observer = syncer.observeSynchronizedItems().test()
        observer.assertValueCount(1)
        //when
        syncer.processLifecycleEvent(AppLifecycleSyncer.Event.SignOut())
        //then
        observer.assertValueCount(2)
                .assertValueAt(1) { synchronizedItems ->
                    synchronizedItems.totalLoyaltyCardBenefit == null && synchronizedItems.totalDiscount == null
                }
    }

    @Test
    fun should_valorize_when_event_with_valorize() {
        //given
        val date = LocalDateTime.now().toJson()
        given(api.synchronize(ShoppingCartSynchronizeRequestJson(null,
                                                                 emptyList(),
                                                                 false)))
                .willAnswer {
                    Single.create<ShoppingCartJson> {
                        it.onSuccess(ShoppingCartJson(date,
                                                      emptyList(),
                                                      null,
                                                      null))
                    }
                }
        given(api.synchronize(ShoppingCartSynchronizeRequestJson(LastSynchronizedShoppingCartJson(date, emptyList()),
                                                                 listOf(event1).map { it.toJson() },
                                                                 true)))
                .willAnswer { successResponse }
        val observer = syncer.observeSynchronizedItems().test()
        observer.assertValueCount(1)
        //when
        syncer.newShoppingCartEvent(ShoppingCartEvent(event1))
        //then
        observer.assertValueCount(2)
                .assertValueAt(1) { synchronizedItems ->
                    synchronizedItems.totalLoyaltyCardBenefit == 1.01 && synchronizedItems.totalDiscount == 2.02
                }
    }

    @Test
    fun should_not_valorize_when_event_with_no_valorize() {
        //given
        val date = LocalDateTime.now().toJson()
        given(api.synchronize(ShoppingCartSynchronizeRequestJson(null,
                                                                 emptyList(),
                                                                 false)))
                .willAnswer {
                    Single.create<ShoppingCartJson> {
                        it.onSuccess(ShoppingCartJson(date,
                                                      emptyList(),
                                                      null,
                                                      null))
                    }
                }
        given(api.synchronize(ShoppingCartSynchronizeRequestJson(LastSynchronizedShoppingCartJson(date, emptyList()),
                                                                 listOf(event2).map { it.toJson() },
                                                                 false))).willAnswer {
            Single.create<ShoppingCartJson> {
                it.onSuccess(ShoppingCartJson(date,
                                              emptyList(),
                                              null,
                                              null))
            }
        }

        val observer = syncer.observeSynchronizedItems().test()
        observer.assertValueCount(1)
        //when
        syncer.newShoppingCartEvent(ShoppingCartEvent(event2))
        //then
        observer.assertValueCount(2)
                .assertValueAt(1) { synchronizedItems ->
                    synchronizedItems.totalLoyaltyCardBenefit == null && synchronizedItems.totalDiscount == null
                }
    }

    @Test
    fun should_clear_cart_succeed() {
        //given
        given(api.clear("accountId")).willAnswer { Completable.complete() }
        //when
        syncer.clearShoppingCart("accountId")
                .test()
                //then
                .assertComplete()
    }

    @Test
    fun should_clear_cart_fail() {
        //given
        given(api.clear("accountId")).willAnswer { Completable.error(Exception()) }
        //when
        syncer.clearShoppingCart("accountId")
                .test()
                //then
                .assertError { it is Exception }
    }

    @Test
    fun should_sync_multiple_events() {
        //given
        val date = LocalDateTime.now().toJson()
        given(api.synchronize(ShoppingCartSynchronizeRequestJson(null,
                                                                 emptyList(),
                                                                 false)))
                .willAnswer {
                    Single.create<ShoppingCartJson> {
                        it.onSuccess(ShoppingCartJson(date,
                                                      emptyList(),
                                                      null,
                                                      null))
                    }
                }
        given(api.synchronize(ShoppingCartSynchronizeRequestJson(LastSynchronizedShoppingCartJson(date, emptyList()),
                                                                 listOf(event1, event2).map { it.toJson() },
                                                                 true))).willAnswer { successResponse }

        val observer = syncer.observeSynchronizedItems().test()
        observer.assertValueCount(1)
        //when
        syncer.newShoppingCartEvents(listOf(ShoppingCartEvent(event1), ShoppingCartEvent(event2)))
        //then
        observer.assertValueCount(2)
                .assertNotComplete()
                .assertNoErrors()
    }


    companion object {
        val event1 = Event.CartEvent("id1",
                                     "privateData1",
                                     1,
                                     true,
                                     true,
                                     LocalDateTime.now())
        val event2 = Event.CartEvent("id2",
                                     "privateData2",
                                     2,
                                     false,
                                     true,
                                     LocalDateTime.now())
    }
}
