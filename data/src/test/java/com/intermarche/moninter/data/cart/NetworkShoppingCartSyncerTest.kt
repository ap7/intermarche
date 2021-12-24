package com.intermarche.moninter.data.cart

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.network.cart.Data as CartData
import com.intermarche.moninter.data.network.cart.EventJson.ProductSubstitutionEventJson
import com.intermarche.moninter.data.network.cart.EventJson.QuantityEventJson
import com.intermarche.moninter.data.network.cart.ShoppingCartApi
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeRequestJson
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson.ValorizationJson
import com.intermarche.moninter.data.network.cart.newcart.CartApi
import com.intermarche.moninter.data.network.product.Data
import com.intermarche.moninter.data.network.store.Data as StoreData
import com.intermarche.moninter.domain.NetworkInfo
import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.cart.CartEvent
import com.intermarche.moninter.domain.cart.CartEventType.CLEAR
import com.intermarche.moninter.domain.cart.CartEventType.QUANTITY
import com.intermarche.moninter.domain.cart.CartEventType.SUBSTITUTION
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.ElementsForSync
import com.intermarche.moninter.domain.cart.SnapshotItem
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.inOrder
import com.intermarche.moninter.utils.kapture
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.twice
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.subjects.PublishSubject
import java.util.concurrent.TimeUnit.MILLISECONDS
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers
import org.mockito.Mock
import org.mockito.Mockito.atMost
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyZeroInteractions
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class NetworkShoppingCartSyncerTest {
    @Mock
    private lateinit var shoppingCartAPI: ShoppingCartApi

    @Mock
    private lateinit var cartApi: CartApi

    @Mock
    private lateinit var shoppingCartRepository: LocalShoppingCartRepository

    @Mock
    private lateinit var networkInfoStream: NetworkInfoStream

    @Mock
    private lateinit var onlinePreferences: OnlinePreferences

    @Mock
    private lateinit var storesManager: UserStoresManager

    private val listCatalog = listOf("MKP", "PDV")
    private val productData = Data().domain
    private val shoppingCartData = CartData()
    private val store = StoreData.Domain().store

    private val syncer by lazy {
        NetworkShoppingCartSyncer(
            shoppingCartRepository,
            storesManager,
            shoppingCartAPI,
            cartApi,
            networkInfoStream,
            onlinePreferences,
            checkoutApi = mock(),
            checkoutTunnelApi = mock(),
            gson = mock()
        )
    }

    private val networkState = PublishSubject.create<Boolean>()

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(mock())
        given(networkInfoStream.observeNetworkInfo()).willReturn(networkState.map { NetworkInfo(it) })
        given(storesManager.getStoreOrError()).willReturn(Single.just(store))
        syncer.initialize()
    }

    @After
    fun tearDown() {
        syncer.tearDown()
    }

    @Test
    fun should_send_event_to_API_when_notify_change() {
        // Given
        val cartSnapshot = CartSnapshot(
            now().minusDays(1),
            listOf(productData.puProduct.toSnapshotItem()),
            acceptSubstitution = true,
            1.0,
            null
        )
        val events = listOf(
            CartEvent(
                0,
                "productId",
                "privateData",
                1,
                false,
                true,
                now(),
                QUANTITY,
                comment = ""
            )
        )
        given(shoppingCartRepository.getElementsForSync(true)).willReturn(
            Single.just(ElementsForSync(cartSnapshot, events))
        )
        given(shoppingCartAPI.synchronize(any(), any(), any(), any())).willReturn(
            Single.just(
                shoppingCartData.json.responseCart1
            )
        )
        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("access", "account"))

        // When
        syncer.notifyChange()
        Thread.sleep(200)

        // Then
        val captor = ArgumentCaptor.forClass(ShoppingCartSynchronizeRequestJson::class.java)
        verify(shoppingCartAPI).synchronize(eq(store.id), any(), captor.kapture(), eq(listCatalog))

        assertThat(captor.value.events).hasSize(1)

        val eventJson = captor.value.events[0]
        assertThat(eventJson).isInstanceOf(QuantityEventJson::class.java)

        val event = captor.value.events[0] as QuantityEventJson
        assertThat(event.productId).isEqualTo("productId")
        assertThat(event.quantityDiff).isEqualTo(1)
        assertThat(event.privateData).isEqualTo("privateData")
        assertThat(captor.value.shoppingCart).isNotNull()
        assertThat(captor.value.shoppingCart!!.products).hasSize(1)

        verify(shoppingCartRepository).setSnapshotAfterSyncBlock(
            eq(events),
            argThat<FilledSynchronizedItems> { it.items.size == shoppingCartData.json.responseCart1.products.size },
            eq(true),
            ArgumentMatchers.isNull()
        )
    }

    @Test
    fun should_send_event_to_API_when_notify_change_with_empty_snapshot_if_not_connected() {
        // Given
        val cartSnapshot = CartSnapshot(
            now().minusDays(1),
            listOf(productData.puProduct.toSnapshotItem()),
            acceptSubstitution = true,
            1.0,
            null
        )
        val events =
            listOf(CartEvent(0, "productId", "privateData", 1, false, true, now(), QUANTITY, ""))
        given(shoppingCartRepository.getElementsForSync(false)).willReturn(
            Single.just(ElementsForSync(cartSnapshot, events))
        )
        given(
            shoppingCartAPI.synchronize(
                any(),
                any(),
                any(),
                eq(listCatalog)
            )
        ).willReturn(Single.just(shoppingCartData.json.responseCart1))
        given(onlinePreferences.getAuthProfile()).willReturn(null)

        // When
        syncer.notifyChange()
        Thread.sleep(200)

        // Then
        val captor = ArgumentCaptor.forClass(ShoppingCartSynchronizeRequestJson::class.java)
        verify(shoppingCartAPI).synchronize(eq(store.id), any(), captor.kapture(), eq(listCatalog))

        assertThat(captor.value.events).hasSize(1)

        val eventJson = captor.value.events[0]
        assertThat(eventJson).isInstanceOf(QuantityEventJson::class.java)

        val event = captor.value.events[0] as QuantityEventJson
        assertThat(event.productId).isEqualTo("productId")
        assertThat(event.quantityDiff).isEqualTo(1)
        assertThat(event.privateData).isEqualTo("privateData")
        assertThat(captor.value.shoppingCart).isNull()

        verify(shoppingCartRepository).setSnapshotAfterSyncBlock(
            eq(events),
            argThat<FilledSynchronizedItems> { it.items.size == shoppingCartData.json.responseCart1.products.size },
            eq(false),
            ArgumentMatchers.isNull()
        )
    }

    @Test
    fun should_always_set_events_dates_superior_to_last_sync_when_synchronize_on_API_call_is_not_connected() {
        // Given
        val lastSyncDate = now().minusSeconds(1) // Last sync was a second ago
        val eventDate = lastSyncDate.minusSeconds(3) // Event date was 3 seconds before it

        val cartSnapshot = CartSnapshot(
            lastSyncDate,
            listOf(productData.puProduct.toSnapshotItem()),
            acceptSubstitution = true,
            1.0,
            null
        )

        val events = listOf(
            CartEvent(
                0,
                "productId",
                "privateData",
                1,
                false,
                true,
                eventDate,
                QUANTITY,
                comment = ""
            )
        )
        given(shoppingCartRepository.getElementsForSync(false)).willReturn(
            Single.just(ElementsForSync(cartSnapshot, events))
        )
        given(
            shoppingCartAPI.synchronize(
                any(),
                any(),
                any(),
                eq(listCatalog)
            )
        ).willReturn(Single.just(shoppingCartData.json.responseCart1))

        // When
        syncer.notifyChange()
        Thread.sleep(200)

        // Then
        verify(shoppingCartAPI).synchronize(
            eq(store.id), any(),
            argThat {
                it.events.size == 1 &&
                    (it.events[0] as QuantityEventJson).modificationDate > lastSyncDate // At all cost, make sure the event date is not inferior to last sync date (or it will be ignored)
            },
            eq(listCatalog)
        )
    }

    @Test
    fun should_always_set_events_dates_superior_to_last_sync_when_synchronize_on_API_call_is_connected() {
        // Given
        val lastSyncDate = now().minusSeconds(1) // Last sync was a second ago
        val eventDate = lastSyncDate.minusSeconds(3) // Event date was 3 seconds before it

        val cartSnapshot = CartSnapshot(
            lastSyncDate,
            listOf(productData.puProduct.toSnapshotItem()),
            true,
            1.0,
            null
        )

        val events = listOf(
            CartEvent(
                0,
                "productId",
                "privateData",
                1,
                false,
                true,
                eventDate,
                QUANTITY,
                comment = ""
            )
        )
        given(onlinePreferences.getAuthProfile()).willReturn(
            AuthProfile(
                "accessToken",
                "accountId"
            )
        )
        given(shoppingCartRepository.getElementsForSync(true)).willReturn(
            Single.just(ElementsForSync(cartSnapshot, events))
        )
        given(
            shoppingCartAPI.synchronize(
                any(),
                any(),
                any(),
                eq(listCatalog)
            )
        ).willReturn(Single.just(shoppingCartData.json.responseCart1))

        // When
        syncer.notifyChange()
        Thread.sleep(200)

        // Then
        verify(shoppingCartAPI).synchronize(
            eq(store.id), any(),
            argThat {
                it.events.size == 1 &&
                    (it.events[0] as QuantityEventJson).modificationDate > lastSyncDate // At all cost, make sure the event date is not inferior to last sync date (or it will be ignored)
            },
            eq(listCatalog)
        )
    }

    @Test
    fun should_group_and_limit_API_calls_when_multiple_calls_happen_at_the_same_time() {
        // Given
        val cartSnapshot = CartSnapshot(
            now().minusDays(1),
            listOf(productData.puProduct.toSnapshotItem()),
            true,
            1.0,
            null
        )
        val events = listOf(
            CartEvent(
                0,
                "productId1",
                "privateData1",
                1,
                false,
                true,
                now(),
                QUANTITY,
                comment = ""
            ),
            CartEvent(
                1,
                "productId2",
                "privateData2",
                2,
                false,
                true,
                now(),
                QUANTITY,
                comment = ""
            )
        )
        given(onlinePreferences.getAuthProfile()).willReturn(
            AuthProfile(
                "accessToken",
                "accountId"
            )
        )
        given(shoppingCartRepository.getElementsForSync(true)).willReturn(
            Single.just(ElementsForSync(cartSnapshot, events))
        )
        given(
            shoppingCartAPI.synchronize(
                any(),
                any(),
                any(),
                eq(listCatalog)
            )
        ).willReturn(Single.timer(200, MILLISECONDS).map { (shoppingCartData.json.responseCart1) })

        // When
        syncer.notifyChange()
        syncer.notifyChange()
        syncer.notifyChange()
        syncer.notifyChange()
        syncer.notifyChange()
        Thread.sleep(450)
        // Then
        verify(shoppingCartAPI, twice()).synchronize(
            eq(store.id), any(),
            argThat {
                it.events.size == 2
            },
            eq(listCatalog)
        )

        verify(shoppingCartRepository, twice()).setSnapshotAfterSyncBlock(
            eq(events),
            argThat<FilledSynchronizedItems> { it.items.size == shoppingCartData.json.responseCart1.products.size },
            any(),
            ArgumentMatchers.isNull()
        )

        verify(shoppingCartRepository, atMost(2)).getElementsForSync(true)
    }

    @Test
    fun should_abort_sync_when_one_is_going_on() {
        // Given
        val cartSnapshot = CartSnapshot(
            now().minusDays(1),
            listOf(productData.puProduct.toSnapshotItem()),
            true,
            1.0,
            null
        )
        val events1 = listOf(
            CartEvent(
                0,
                "productId1",
                "privateData1",
                1,
                false,
                true,
                now(),
                QUANTITY,
                comment = ""
            )
        )
        val events2 = listOf(
            CartEvent(
                1,
                "productId2",
                "privateData2",
                2,
                false,
                true,
                now(),
                QUANTITY,
                comment = ""
            )
        )
        given(shoppingCartRepository.getElementsForSync(false)).willReturn(
            // First call
            Single.just(ElementsForSync(cartSnapshot, events1)),

            // Second call
            Single.just(ElementsForSync(cartSnapshot, events2))
        )

        given(shoppingCartAPI.synchronize(any(), any(), any(), eq(listCatalog))).willReturn(
            // Each call will take very long time to terminate
            Single.timer(500, MILLISECONDS)
                .map { shoppingCartData.json.responseCart1 }
        )

        // When
        syncer.notifyChange()
        Thread.sleep(400)
        syncer.notifyChange()
        Thread.sleep(800)

        // Then
        inOrder(shoppingCartAPI, shoppingCartRepository) {
            verify(shoppingCartAPI, once()).synchronize(
                eq(store.id), any(),
                argThat { request ->
                    request.events.size == 1 && request.events[0].let { it is QuantityEventJson && it.productId == "productId1" }
                },
                eq(listCatalog)
            )

            verify(shoppingCartAPI, once()).synchronize(
                eq(store.id), any(),
                argThat { request ->
                    request.events.size == 1 && request.events[0].let { it is QuantityEventJson && it.productId == "productId2" }
                },
                eq(listCatalog)
            )
        }
    }

    @Test
    fun should_reschedule_for_sync_when_a_previous_sync_finished() {
        // Given
        val cartSnapshot = CartSnapshot(
            now().minusDays(1),
            listOf(productData.puProduct.toSnapshotItem()),
            true,
            1.0,
            null
        )
        val events1 = listOf(
            CartEvent(
                0,
                "productId1",
                "privateData1",
                1,
                false,
                true,
                now(),
                QUANTITY,
                comment = ""
            )
        )
        val events2 = listOf(
            CartEvent(
                1,
                "productId2",
                "privateData2",
                2,
                false,
                true,
                now(),
                QUANTITY,
                comment = ""
            )
        )
        given(onlinePreferences.getAuthProfile()).willReturn(
            AuthProfile(
                "accessToken",
                "accountId"
            )
        )
        given(shoppingCartRepository.getElementsForSync(true)).willReturn(
            // First call
            Single.just(ElementsForSync(cartSnapshot, events1)),

            // Second call
            Single.just(ElementsForSync(cartSnapshot, events2))
        )

        given(shoppingCartAPI.synchronize(any(), any(), any(), eq(listCatalog))).willReturn(
            // Each call will take very long time to terminate
            Single.timer(500, MILLISECONDS)
                .map { shoppingCartData.json.responseCart1 }
        )

        // When
        syncer.notifyChange()
        syncer.notifyChange()
        Thread.sleep(1000)

        // Then
        inOrder(shoppingCartAPI, shoppingCartRepository) {
            verify(shoppingCartAPI, once()).synchronize(
                eq(store.id), any(),
                argThat { request ->
                    request.events.size == 1 && request.events[0].let { it is QuantityEventJson && it.productId == "productId1" }
                },
                eq(listCatalog)
            )

            verify(shoppingCartAPI, once()).synchronize(
                eq(store.id), any(),
                argThat { request ->
                    request.events.size == 1 && request.events[0].let { it is QuantityEventJson && it.productId == "productId2" }
                },
                eq(listCatalog)
            )
        }
    }

    @Test
    fun should_not_crash_when_a_problem_happened_with_API_call() {
        // Given
        val cartSnapshot = CartSnapshot(
            now().minusDays(1),
            listOf(productData.puProduct.toSnapshotItem()),
            true,
            1.0,
            null
        )
        val events = listOf(
            CartEvent(
                0,
                "productId1",
                "privateData1",
                1,
                false,
                true,
                now(),
                QUANTITY,
                comment = ""
            ),
            CartEvent(
                1,
                "productId2",
                "privateData2",
                2,
                false,
                true,
                now(),
                QUANTITY,
                comment = ""
            )
        )

        // When
        syncer.notifyChange()
        Thread.sleep(400)

        // Then
        verify(shoppingCartRepository, never()).setSnapshotAfterSync(
            any(),
            any<FilledSynchronizedItems>(),
            any(),
            ArgumentMatchers.isNull()
        )
    }

    @Test
    fun should_call_force_synch_and_save_and_return_valorisation_when_force_sync() {
        // Given
        val totalDiscount = 3.50
        val totalLoyaltyBenefit = 4.08
        val cartSnapshot = CartSnapshot(
            now().minusDays(1),
            listOf(productData.puProduct.toSnapshotItem()),
            true,
            1.0,
            null
        )
        val events = listOf(
            CartEvent(
                0,
                "productId1",
                "privateData1",
                1,
                false,
                true,
                now(),
                QUANTITY,
                comment = ""
            ),
            CartEvent(
                1,
                "productId2",
                "privateData2",
                2,
                false,
                true,
                now(),
                QUANTITY,
                comment = ""
            )
        )
        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("access", "account"))
        given(shoppingCartRepository.getElementsForSync(true)).willReturn(
            Single.just(ElementsForSync(cartSnapshot, events))
        )
        given(shoppingCartAPI.synchronize(any(), any(), any(), eq(listCatalog))).willReturn(
            Single.just(
                shoppingCartData.json.responseCart1.copy(
                    valorization = ValorizationJson(
                        totalDiscount,
                        "SUCCESS",
                        totalLoyaltyBenefit,
                        "SUCCESS",
                        emptyList()
                    )
                )
            )
        )

        // When
        syncer.testing = true
        val test = syncer.forceSyncNow(true).test()

        // Then
        test.assertNoErrors()
            .assertValue { it is FilledSynchronizedItems && it.totalDiscount == totalDiscount }
            .assertValue { it is FilledSynchronizedItems && it.totalLoyaltyCardBenefit == totalLoyaltyBenefit }
            .assertValue { it is FilledSynchronizedItems && it.items.size == shoppingCartData.json.responseCart1.products.size }

        verify(shoppingCartAPI, once()).synchronize(
            eq(store.id),
            argThat { actions ->
                actions.contains("VALORISATION") && actions.contains("ANIMATIONS")
            },
            argThat { request ->
                request.events.size == 2 && request.events[0].let { it is QuantityEventJson && it.productId == "productId1" }
            },
            eq(listCatalog)
        )
        verify(shoppingCartRepository, atMost(1)).getElementsForSync(true)
    }

    @Test
    fun should_try_a_synchro_when_network_is_up_is_connected() {
        // Given
        val cartSnapshot = CartSnapshot(
            now().minusDays(1),
            listOf(productData.puProduct.toSnapshotItem()),
            true,
            1.0,
            null
        )
        val events = listOf(
            CartEvent(
                0,
                "productId",
                "privateData",
                1,
                false,
                true,
                now(),
                QUANTITY,
                comment = ""
            )
        )
        given(onlinePreferences.getAuthProfile()).willReturn(
            AuthProfile(
                "accessToken",
                "accountId"
            )
        )
        given(shoppingCartRepository.getElementsForSync(true)).willReturn(
            Single.just(ElementsForSync(cartSnapshot, events))
        )
        given(
            shoppingCartAPI.synchronize(
                any(),
                any(),
                any(),
                eq(listCatalog)
            )
        ).willReturn(Single.just(shoppingCartData.json.responseCart1))

        // When
        networkState.onNext(true)
        Thread.sleep(200)

        // Then
        verify(shoppingCartAPI).synchronize(any(), any(), any(), eq(listCatalog))
        verify(shoppingCartRepository).setSnapshotAfterSyncBlock(
            any(),
            any<FilledSynchronizedItems>(),
            any(),
            ArgumentMatchers.isNull()
        )
    }

    @Test
    fun should_try_a_synchro_when_network_is_up_is_not_connected() {
        // Given
        val cartSnapshot = CartSnapshot(
            now().minusDays(1),
            listOf(productData.puProduct.toSnapshotItem()),
            true,
            1.0,
            null
        )
        val events = listOf(
            CartEvent(
                0,
                "productId",
                "privateData",
                1,
                false,
                true,
                now(),
                QUANTITY,
                comment = ""
            )
        )
        given(shoppingCartRepository.getElementsForSync(false)).willReturn(
            Single.just(ElementsForSync(cartSnapshot, events))
        )
        given(
            shoppingCartAPI.synchronize(
                any(),
                any(),
                any(),
                eq(listCatalog)
            )
        ).willReturn(Single.just(shoppingCartData.json.responseCart1))

        // When
        networkState.onNext(true)
        Thread.sleep(200)

        // Then
        verify(shoppingCartAPI).synchronize(any(), any(), any(), eq(listCatalog))
        verify(shoppingCartRepository).setSnapshotAfterSyncBlock(
            any(),
            any<FilledSynchronizedItems>(),
            any(),
            ArgumentMatchers.isNull()
        )
    }

    @Test
    fun should_not_try_a_synchro_when_network_is_declared_down() {
        // Given

        // When
        networkState.onNext(false)
        Thread.sleep(200)

        // Then
        verifyZeroInteractions(shoppingCartAPI)
        verifyZeroInteractions(shoppingCartRepository)
    }

    @Test
    fun should_ignore_events_before_CLEAR_then_call_clear_then_other_events_when_CLEAR_is_called() {
        // Given
        val cartSnapshot = CartSnapshot(
            now().minusDays(1),
            listOf(productData.puProduct.toSnapshotItem()),
            true,
            1.0,
            null
        )
        val events = listOf(
            CartEvent(
                0,
                "productId",
                "privateData",
                1,
                false,
                true,
                now(),
                type = QUANTITY,
                comment = ""
            ),
            CartEvent(1, "", "", 1, false, false, now(), type = CLEAR, comment = ""),
            CartEvent(
                2,
                "productId2",
                "privateData2",
                1,
                false,
                false,
                now(),
                type = QUANTITY,
                comment = ""
            )
        )
        given(shoppingCartRepository.getElementsForSync(true)).willReturn(
            Single.just(ElementsForSync(cartSnapshot, events))
        )
        given(
            shoppingCartAPI.synchronize(
                any(),
                any(),
                any(),
                eq(listCatalog)
            )
        ).willReturn(Single.just(shoppingCartData.json.responseCart1))
        given(shoppingCartAPI.clear(any())).willReturn(Completable.complete())
        given(onlinePreferences.getAuthProfile()).willReturn(
            AuthProfile(
                "accessToken",
                "accountId"
            )
        )

        // When
        syncer.notifyChange()
        Thread.sleep(200)

        // Then
        val captor = ArgumentCaptor.forClass(ShoppingCartSynchronizeRequestJson::class.java)
        inOrder(shoppingCartAPI, shoppingCartRepository) {
            verify(shoppingCartAPI).clear(eq("accountId"))
            verify(shoppingCartAPI).synchronize(
                eq(store.id),
                any(),
                captor.kapture(),
                eq(listCatalog)
            )
            verify(shoppingCartRepository).setSnapshotAfterSyncBlock(
                eq(events),
                any<FilledSynchronizedItems>(),
                any(),
                ArgumentMatchers.isNull()
            ) // Check that ALL events are validated, and not only events that were effectively sent for synchro
        }
        assertThat(captor.value.events).hasSize(1)
        assertThat(captor.value.shoppingCart).isNull()
        assertThat(captor.value.events[0]).isInstanceOf(QuantityEventJson::class.java)
        assertThat((captor.value.events[0] as QuantityEventJson).productId).isEqualTo("productId2")
    }

    @Test
    fun should_send_an_event_without_quantity_when_it_is_substitution() {
        // Given
        given(onlinePreferences.getAuthProfile()).willReturn(
            AuthProfile(
                "accessToken",
                "accountId"
            )
        )
        given(shoppingCartRepository.getElementsForSync(true)).willReturn(
            Single.just(
                ElementsForSync(
                    snapshot = null,
                    events = listOf(
                        CartEvent(
                            0,
                            "productId",
                            "privateData",
                            1,
                            false,
                            false,
                            now(),
                            SUBSTITUTION,
                            comment = ""
                        )
                    )
                )
            )
        )
        given(
            shoppingCartAPI.synchronize(
                any(),
                any(),
                any(),
                eq(listCatalog)
            )
        ).willReturn(Single.just(shoppingCartData.json.responseCart1))

        // When
        syncer.notifyChange()
        Thread.sleep(200)

        // Then
        val captor = ArgumentCaptor.forClass(ShoppingCartSynchronizeRequestJson::class.java)
        verify(shoppingCartAPI).synchronize(eq(store.id), any(), captor.kapture(), eq(listCatalog))
        captor.value.let {
            assertThat(it.events).hasSize(1)
            assertThat((it.events[0])).isInstanceOf(ProductSubstitutionEventJson::class.java)
            assertThat((it.events[0] as ProductSubstitutionEventJson).acceptsSubstitution).isFalse()
        }
    }

    @Test
    fun should_skip_CLEAR_on_API_when_user_is_not_logged() {
        val cartSnapshot = CartSnapshot(
            now().minusDays(1),
            listOf(productData.puProduct.toSnapshotItem()),
            true,
            1.0,
            null
        )
        val events = listOf(
            CartEvent(0, "productId", "privateData", 1, false, true, now(), QUANTITY, comment = ""),
            CartEvent(1, "", "", 0, false, false, now(), CLEAR, comment = ""),
            CartEvent(2, "productId", "privateData", 1, false, true, now(), QUANTITY, comment = "")
        )
        given(shoppingCartRepository.getElementsForSync(false)).willReturn(
            Single.just(ElementsForSync(cartSnapshot, events))
        )

        given(
            shoppingCartAPI.synchronize(
                any(),
                any(),
                any(),
                eq(listCatalog)
            )
        ).willReturn(Single.just(shoppingCartData.json.responseCart1))

        given(onlinePreferences.getAuthProfile()).willReturn(null)

        // When
        syncer.notifyChange()
        Thread.sleep(200)

        // Then
        inOrder(shoppingCartRepository, shoppingCartAPI) {
            verify(shoppingCartAPI, once()).synchronize(
                eq(store.id),
                any(),
                argThat { it.events.size == 2 },
                eq(listCatalog)
            )
            verify(shoppingCartRepository, once()).setSnapshotAfterSyncBlock(
                any(),
                any<FilledSynchronizedItems>(),
                any(),
                ArgumentMatchers.isNull()
            )
            verify(shoppingCartAPI, never()).clear(any())
        }
    }
}

private fun Product.toSnapshotItem() = SnapshotItem(
    productId = this.idProduit,
    privateData = this.privateData!!,
    acceptSubstitution = true,
    quantity = 1,
    price = 7.43,
    comment = ""
)
