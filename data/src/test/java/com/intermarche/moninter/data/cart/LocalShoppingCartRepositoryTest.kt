package com.intermarche.moninter.data.cart

import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.cart.DaoCartEventType.CLEAR
import com.intermarche.moninter.data.cart.DaoCartEventType.QUANTITY
import com.intermarche.moninter.data.cart.DaoCartEventType.SNAPSHOT
import com.intermarche.moninter.data.cart.DaoCartEventType.SUBSTITUTION
import com.intermarche.moninter.data.network.product.Data
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems.Empty
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.check
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.inOrder
import com.intermarche.moninter.utils.kapture
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.twice
import com.intermarche.moninter.utils.withPredicates
import io.reactivex.Completable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.ZonedDateTime

@RunWith(MockitoJUnitRunner::class)
class LocalShoppingCartRepositoryTest {

    private val repository: LocalShoppingCartRepository by lazy {
        LocalShoppingCartRepository(dao, converter)
    }

    @Mock private lateinit var dao: LocalShoppingCartDao
    @Mock private lateinit var converter: ProductToDatabaseEntityConverter

    val domain = Data.Domain()
    private val defaultProduct = domain.puProduct

    @Before
    fun init() {
        given(converter.toJson(any())).willReturn("____product____")
        given(dao.getAllEvents()).willReturn(Single.just(emptyList()))
        given(dao.replaceSnapshot(any(), any(), any(), any())).willReturn(Completable.complete())
        given(dao.insert(any())).willReturn(Completable.complete())
        ItmSchedulers.initForTests()
    }

    @Test
    fun should_add_product_in_memory_and_add_event_when_add_product_and_empty_cart() {
        // Given

        // When
        repository.addOrUpdate(defaultProduct, 1, true)

        // Then
        Truth.assertThat(repository[defaultProduct.ean13]!!.product).isEqualTo(defaultProduct)
        Mockito.verify(dao).insert(argThat {
            it.productId == defaultProduct.ean13 && it.quantityDiff == 1 && it.type == QUANTITY
        })
    }

    @Test
    fun should_update_product_in_memory_and_add_event_when_add_existing_product() {
        // Given

        // When
        repository.addOrUpdate(defaultProduct, 1, true)
        repository.addOrUpdate(defaultProduct, 3, true)

        // Then
        Truth.assertThat(repository[defaultProduct.ean13]!!.product).isEqualTo(defaultProduct)
        Truth.assertThat(repository[defaultProduct.ean13]!!.quantityIncrementCount).isEqualTo(3)
        inOrder(dao) {
            verify(dao).insert(argThat {
                it.productId == defaultProduct.ean13 && it.quantityDiff == 1 && it.type == QUANTITY
            })
            verify(dao).insert(argThat {
                it.productId == defaultProduct.ean13 && it.quantityDiff == 2 && it.type == QUANTITY
            })
        }
    }

    @Test
    fun should_fetch_DAO_into_memory_when_first_get() {
        // Given
        val event = DaoCartEvent(defaultProduct.ean13, "--private--data--", "________productGSON______", 2, true, QUANTITY, System.currentTimeMillis())
        given(dao.getAllEvents()).willReturn(Single.just(listOf(event)))
        given(converter.fromJson(eq(event.productJson))).willReturn(defaultProduct)

        // When
        val item = repository[defaultProduct.ean13]

        // Then
        Truth.assertThat(item).isNotNull()
        Truth.assertThat(item!!.product).isEqualTo(defaultProduct)
        Truth.assertThat(item.quantityIncrementCount).isEqualTo(2)
    }

    @Test
    fun should_have_empty_item_when_dao_event_remove_it() {
        // Given
        val event1 = DaoCartEvent(defaultProduct.ean13, "--private--data--", "________productGSON______", 2, true, QUANTITY, System.currentTimeMillis())
        val event2 = DaoCartEvent(defaultProduct.ean13, "--private--data--", "________productGSON______", -2, true, QUANTITY, System.currentTimeMillis())
        given(dao.getAllEvents()).willReturn(Single.just(listOf(event1, event2)))
        given(converter.fromJson(eq(event1.productJson))).willReturn(defaultProduct)
        given(converter.fromJson(eq(event2.productJson))).willReturn(defaultProduct)

        // When
        val item = repository[defaultProduct.ean13]

        // Then
        Truth.assertThat(item).isNull()
    }

    @Test
    fun should_have_list_of_all_items_when_get_all() {
        // Given
        given(dao.getAllEvents()).willReturn(Single.just(emptyList()))
        repository.addOrUpdate(defaultProduct.copy(ean13 = "product1"), 1, true)
        repository.addOrUpdate(defaultProduct.copy(ean13 = "product2"), 1, true)
        repository.addOrUpdate(defaultProduct.copy(ean13 = "product3"), 2, true)
        repository.addOrUpdate(defaultProduct.copy(ean13 = "product3"), 0, true)

        // When
        val items = repository.getAll()

        // Then
        Truth.assertThat(items).hasSize(2)
        Truth.assertThat(items).withPredicates().contains { it is Item && it.product.ean13 == "product1" }
        Truth.assertThat(items).withPredicates().contains { it is Item && it.product.ean13 == "product2" }
        Truth.assertThat(items).withPredicates().doesNotContain { it is Item && it.product.ean13 == "product3" }
    }

    @Test
    fun should_create_dao_event_and_remove_quantity_when_delete_product() {
        //Given
        val currentQuantity = 3
        val event1 = DaoCartEvent(defaultProduct.ean13, "--private--data--", "________productGSON______", currentQuantity, true, SNAPSHOT, System.currentTimeMillis())
        val event2 = DaoCartEvent("product2", "--private--data--", "________productGSON2______", 1, true, QUANTITY, System.currentTimeMillis())
        given(dao.getAllEvents()).willReturn(Single.just(listOf(event1, event2)))
        given(converter.fromJson(eq(event1.productJson))).willReturn(defaultProduct)
        given(converter.fromJson(eq(event2.productJson))).willReturn(defaultProduct.copy(ean13 = "product2"))
        //When
        repository.delete(defaultProduct.ean13)

        //Then
        verify(dao).insert(argThat {
            it.type == QUANTITY
                    && it.productId == defaultProduct.ean13
                    && it.quantityDiff == -currentQuantity
        })
        Truth.assertThat(repository[defaultProduct.ean13]).isNull()
    }

    @Test
    fun should_get_snapshots_and_events_when_get_elements_for_sync() {
        // Given
        val lastSyncDate = now()
        val event1 = DaoCartEvent(defaultProduct.ean13, "--private--data--", "________productGSON______", 1, true, SNAPSHOT, System.currentTimeMillis())
        val event2 = DaoCartEvent("product2", "--private--data--", "________productGSON2______", 1, true, QUANTITY, System.currentTimeMillis())
        given(dao.getAllEvents()).willReturn(Single.just(listOf(event1, event2)))
        given(dao.lastSnapshotDate).willReturn(lastSyncDate)
        given(dao.substitutable).willReturn(true)
        given(converter.fromJson(any())).willReturn(defaultProduct)

        // When
        val test = repository.getElementsForSync().test()

        // Then
        test.assertValueCount(1)
                .check(0) { (snapshot, events, isSubstitutable) ->
                    Truth.assertThat(snapshot!!.syncedItems).hasSize(1)
                    Truth.assertThat(snapshot.syncedItems).withPredicates().contains { (it as SnapshotItem).productId == defaultProduct.ean13 }
                    Truth.assertThat(snapshot.lastSyncDate).isEqualTo(lastSyncDate)

                    Truth.assertThat(events).hasSize(1)
                    Truth.assertThat(events).withPredicates().contains { (it as CartEvent).productId == "product2" }
                    Truth.assertThat(isSubstitutable).isTrue()
                }
    }

    @Test
    fun should_squash_dao_contents_when_set_snapshot_after_sync() {
        // Given
        val lastSynchronizedDateTime = ZonedDateTime.now()
        val validatedEvent = CartEvent(12345L, "productId", "privateData", 1, true, true, now(), CartEventType.QUANTITY)

        val validatedItems = listOf(
                validatedEvent
        )
        val items = listOf(
                Item(defaultProduct, 1, true)
        )
        val synchronizedItems = FilledSynchronizedItems(lastSynchronizedDateTime, items, null, null, true)

        // When
        repository.setSnapshotAfterSync(validatedItems, synchronizedItems)

        // FIXME also verify that contents of repository are up to date, and change is notified

        // Then
        verify(dao).replaceSnapshot(
                eq(listOf(12345L)),
                argThat { it.size == 1 && it[0].productId == defaultProduct.ean13 && it[0].type == SNAPSHOT },
                eq(lastSynchronizedDateTime),
                eq(true)
        )

    }

    @Test
    fun should_publish_an_event_when_data_was_added() {
        // Given

        // When
        val test = repository.changes.test()
        repository.addOrUpdate(defaultProduct, 1, false)

        // Then
        test.assertValueCount(1)

    }

    @Test
    fun should_publish_an_event_when_data_existed_and_was_deleted() {
        // Given
        val event = DaoCartEvent(defaultProduct.ean13, "--private--data--", "________productGSON______", 1, true, SNAPSHOT, System.currentTimeMillis())
        given(dao.getAllEvents()).willReturn(Single.just(listOf(event)))
        given(converter.fromJson(eq(event.productJson))).willReturn(defaultProduct)

        // When
        val test = repository.changes.test()
        repository.delete(defaultProduct.ean13)

        // Then
        test.assertValueCount(1)
    }

    @Test
    fun should_not_publish_an_event_when_data_did_not_exist_before_deletion() {
        // Given
        given(dao.getAllEvents()).willReturn(Single.just(emptyList()))

        // When
        val test = repository.changes.test()
        repository.delete(defaultProduct.ean13)

        // Then
        test.assertValueCount(0)
    }

    @Test
    fun should_reload_snapshot_when_data_was_written_from_server() {
        // Given
        val event = DaoCartEvent(defaultProduct.ean13, "--private--data--", "________productGSON______", 1, true, SNAPSHOT, System.currentTimeMillis())
        given(dao.getAllEvents()).willReturn(
                Single.just(listOf(event)), // Before
                Single.just(emptyList()) // After
        )
        given(converter.fromJson(any())).willReturn(defaultProduct)

        // When
        val test = repository.changes.test()
        repository.setSnapshotAfterSync(emptyList(), Empty)

        // Then
        assertThat(repository.getAll()).isEmpty()
        test.assertValueCount(1)
        verify(dao, twice()).getAllEvents()
    }

    @Test
    fun should_have_an_empty_basket_when_data_is_dropped() {
        // Given
        given(dao.getAllEvents()).willReturn(Single.just(emptyList()))
        repository.addOrUpdate(defaultProduct.copy(ean13 = "product1"), 1, true)
        repository.addOrUpdate(defaultProduct.copy(ean13 = "product2"), 1, true)
        repository.addOrUpdate(defaultProduct.copy(ean13 = "product3"), 2, true)
        repository.addOrUpdate(defaultProduct.copy(ean13 = "product3"), 0, true)
        given(dao.clear()).willReturn(Completable.complete())

        // When
        val test = repository.changes.test()
        repository.drop()

        // Then
        assertThat(repository["product1"]).isNull()
        assertThat(repository.getAll()).isEmpty()
        verify(dao).clear()
        test.assertValueCount(1)
    }


    @Test
    fun should_append_a_clear_event_when_clear_is_called() {
        // Given
        given(dao.getAllEvents()).willReturn(Single.just(emptyList()))
        repository.addOrUpdate(defaultProduct.copy(ean13 = "product1"), 1, true)
        repository.addOrUpdate(defaultProduct.copy(ean13 = "product2"), 1, true)
        repository.addOrUpdate(defaultProduct.copy(ean13 = "product3"), 2, true)
        repository.addOrUpdate(defaultProduct.copy(ean13 = "product3"), 0, true)

        // When
        val test = repository.changes.test()
        repository.clearBasket()

        // Then
        assertThat(repository.getAll()).isEmpty()
        verify(dao).insert(argThat { it.type == CLEAR })
        test.assertValueCount(1)
    }

    @Test
    fun should_ignore_all_data_prior_to_clear_event_when_CLEAR_is_in_the_pipe() {
        // Given
        val event1 = DaoCartEvent(defaultProduct.ean13, "--private--data--", "________productGSON______", 1, true, SNAPSHOT, System.currentTimeMillis())
        val event2 = DaoCartEvent("product2", "--private--data--", "________productGSON2______", 1, true, QUANTITY, System.currentTimeMillis())
        val event3 = DaoCartEvent("", "", "", 0, false, CLEAR, System.currentTimeMillis())
        val event4 = event2.copy(quantityDiff = 3)

        given(dao.getAllEvents()).willReturn(Single.just(listOf(event1, event2, event3, event4)))
        given(converter.fromJson(eq(event1.productJson))).willReturn(defaultProduct)
        val product2 = defaultProduct.copy(ean13 = "product2")
        given(converter.fromJson(eq(event2.productJson))).willReturn(product2)

        // When
        val data = repository.getAll()

        // Then
        assertThat(data).hasSize(1)
        assertThat(data).withPredicates().contains { it is Item && it.product == product2 }


    }

    @Test
    fun should_publish_a_substitution_event_when_quantity_did_not_change() {
        // Given
        val product = defaultProduct
        val event = DaoCartEvent(defaultProduct.ean13, "--private--data--", "________productGSON______", 1, true, SNAPSHOT, System.currentTimeMillis())
        given(dao.getAllEvents()).willReturn(Single.just(listOf(event)))
        given(converter.fromJson(eq(event.productJson))).willReturn(product)

        // When
        repository.addOrUpdate(product, 1, false)

        // Then
        assertThat(repository[product.ean13]).isNotNull()
        assertThat(repository[product.ean13]!!.quantityIncrementCount).isEqualTo(1)
        assertThat(repository[product.ean13]!!.acceptsSubstitution).isFalse()

        val captor = ArgumentCaptor.forClass(DaoCartEvent::class.java)
        verify(dao).insert(captor.kapture())
        assertThat(captor.value.acceptsSubstitution).isFalse()
        assertThat(captor.value.type).isEqualTo(SUBSTITUTION)
        assertThat(captor.value.quantityDiff).isEqualTo(0)
    }

    @Test
    fun should_read_substitution_events_when_initialization_contains_SUBSTITUTION() {
        // Given
        val event1 = DaoCartEvent(defaultProduct.ean13, "--private--data--", "________productGSON______", 1, true, SNAPSHOT, System.currentTimeMillis())
        val event2 = DaoCartEvent("product2", "--private--data--", "________productGSON2______", 1, true, QUANTITY, System.currentTimeMillis())
        val event3 = DaoCartEvent("product2", "--private--data--", "________productGSON2______", 0, false, SUBSTITUTION, System.currentTimeMillis())

        given(dao.getAllEvents()).willReturn(Single.just(listOf(event1, event2, event3)))
        given(converter.fromJson(eq(event1.productJson))).willReturn(defaultProduct)
        val product2 = defaultProduct.copy(ean13 = "product2")
        given(converter.fromJson(eq(event2.productJson))).willReturn(product2)

        // When
        val allElements = repository.getAll().toList()

        // Then
        assertThat(allElements).hasSize(2)
        assertThat(allElements[1].product).isEqualTo(product2)
        assertThat(allElements[1].acceptsSubstitution).isFalse()

    }
}