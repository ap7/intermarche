package com.intermarche.moninter.data.cart

import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.cart.DaoCartEventType.CART_SUBSTITUTION
import com.intermarche.moninter.data.cart.DaoCartEventType.CLEAR
import com.intermarche.moninter.data.cart.DaoCartEventType.COMMENT
import com.intermarche.moninter.data.cart.DaoCartEventType.QUANTITY
import com.intermarche.moninter.data.cart.DaoCartEventType.QUANTITY_MKP
import com.intermarche.moninter.data.cart.DaoCartEventType.SNAPSHOT
import com.intermarche.moninter.data.cart.DaoCartEventType.SUBSTITUTION
import com.intermarche.moninter.data.network.product.Data
import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.domain.cart.CartEvent
import com.intermarche.moninter.domain.cart.CartEventType
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SnapshotItem
import com.intermarche.moninter.domain.cart.SynchronizedItems.Empty
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.check
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.inOrder
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.toJavaArrayList
import com.intermarche.moninter.utils.twice
import com.intermarche.moninter.utils.withPredicates
import io.reactivex.Completable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.ZonedDateTime

@RunWith(MockitoJUnitRunner::class)
class LocalShoppingCartRepositoryTest {

    private val repository: LocalShoppingCartRepository by lazy {
        LocalShoppingCartRepository(dao, converter, true, mock(), mock(), mock())
    }

    @Mock
    private lateinit var dao: LocalShoppingCartDao

    @Mock
    private lateinit var converter: ProductToDatabaseEntityConverter

    @Mock
    private lateinit var uuid: UniqueIdGenerator

    val domain = Data.Domain()
    private val defaultProduct = domain.puProduct
    private val defaultMkpProduct = domain.mkpProduct

    @Before
    fun init() {
        FeatureFlippingLocal.init(mock())
        given(converter.toJson(any())).willReturn("____product____")
        given(dao.getAllEvents()).willReturn(Single.just(emptyList()))
        given(
            dao.replaceSnapshot(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
            )
        ).willReturn(Completable.complete())
        given(dao.insert(any())).willReturn(Completable.complete())
        ItmSchedulers.initForTests()
    }

    @Test
    fun should_add_product_in_memory_and_add_event_when_add_product_and_empty_cart() {
        // Given

        // When
        repository.addProductToCart(defaultProduct, 1) {}

        // Then
        Truth.assertThat(repository[defaultProduct.idProduit]!!.product).isEqualTo(defaultProduct)
        verify(dao).insert(
            argThat {
                it.productId == defaultProduct.idProduit && it.quantityDiff == 1 && it.type == QUANTITY &&
                    it.itemId == null
            }
        )
    }

    @Test
    fun should_add_mkp_product_in_memory_and_add_event_when_add_product_and_empty_cart() {
        // Given

        // When
        repository.addMkpProductToCart(
            defaultMkpProduct,
            "91156",
            quantityDiff = 1,
            isUserConnected = false,
            onSuccess = {}
        )

        // Then
        assertThat(repository[defaultMkpProduct.idProduit, "91156"]!!.product).isEqualTo(
            defaultMkpProduct
        )
        verify(dao).insert(
            argThat {
                it.productId == defaultMkpProduct.idProduit && it.quantityDiff == 1 && it.type == QUANTITY_MKP &&
                    it.itemId == null
            }
        )
    }

    @Test
    fun should_add_comment_event_in_memory() {
        // When
        repository.addOrUpdateComment(defaultProduct, "test")
        // Then
        verify(dao).insert(
            argThat {
                it.productId == defaultProduct.idProduit && it.type == COMMENT && it.comment == "test" &&
                    it.itemId == null
            }
        )
    }

    @Test
    fun should_update_product_in_memory_and_add_event_when_add_existing_product() {
        // Given

        // When
        repository.addProductToCart(defaultProduct, 1, {})
        repository.addProductToCart(defaultProduct, 2, {})

        // Then
        Truth.assertThat(repository[defaultProduct.idProduit]!!.product).isEqualTo(defaultProduct)
        Truth.assertThat(repository[defaultProduct.idProduit]!!.quantityIncrementCount).isEqualTo(3)
        inOrder(dao) {
            verify(dao).insert(
                argThat {
                    it.productId == defaultProduct.idProduit && it.quantityDiff == 1 && it.type == QUANTITY
                }
            )
            verify(dao).insert(
                argThat {
                    it.productId == defaultProduct.idProduit && it.quantityDiff == 2 && it.type == QUANTITY
                }
            )
        }
    }

    @Test
    fun should_update_mkp_product_in_memory_and_add_event_when_add_existing_product() {
        // Given

        // When
        repository.addMkpProductToCart(
            defaultMkpProduct,
            "91156",
            quantityDiff = 1,
            isUserConnected = false,
            onSuccess = {}
        )
        repository.addMkpProductToCart(
            defaultMkpProduct,
            "91156",
            quantityDiff = 2,
            isUserConnected = false,
            onSuccess = {}
        )

        // Then
        Truth.assertThat(repository[defaultMkpProduct.idProduit, "91156"]!!.product)
            .isEqualTo(defaultMkpProduct)
        Truth.assertThat(repository[defaultMkpProduct.idProduit, "91156"]!!.quantityIncrementCount)
            .isEqualTo(3)
        inOrder(dao) {
            verify(dao).insert(
                argThat {
                    it.productId == defaultMkpProduct.idProduit && it.quantityDiff == 1 && it.type == QUANTITY_MKP
                }
            )
            verify(dao).insert(
                argThat {
                    it.productId == defaultMkpProduct.idProduit && it.quantityDiff == 2 && it.type == QUANTITY_MKP
                }
            )
        }
    }

    @Test
    fun should_fetch_DAO_into_memory_when_first_get() {
        // Given
        val event = quantityEvent(
            defaultProduct.idProduit,
            "--private--data--",
            "________productGSON______",
            2,
            System.currentTimeMillis()
        )
        given(dao.getAllEvents()).willReturn(Single.just(listOf(event)))
        given(converter.fromJson(eq(event.productJson))).willReturn(defaultProduct)

        // When
        val item = repository[defaultProduct.idProduit]

        // Then
        assertThat(item).isNotNull()
        assertThat(item!!.product).isEqualTo(defaultProduct)
        assertThat(item.quantityIncrementCount).isEqualTo(2)
    }

    @Test
    fun should_have_empty_item_when_dao_event_remove_it() {
        // Given
        val event1 = quantityEvent(
            defaultProduct.idProduit,
            "--private--data--",
            "________productGSON______",
            2,
            System.currentTimeMillis()
        )
        val event2 = quantityEvent(
            defaultProduct.idProduit,
            "--private--data--",
            "________productGSON______",
            -2,
            System.currentTimeMillis()
        )
        given(dao.getAllEvents()).willReturn(Single.just(listOf(event1, event2)))
        given(converter.fromJson(eq(event1.productJson))).willReturn(defaultProduct)
        given(converter.fromJson(eq(event2.productJson))).willReturn(defaultProduct)

        // When
        val item = repository[defaultProduct.idProduit]

        // Then
        Truth.assertThat(item).isNull()
    }

    @Test
    fun should_have_list_of_all_items_when_get_all() {
        // Given
        given(dao.getAllEvents()).willReturn(Single.just(emptyList()))
        repository.addProductToCart(defaultProduct.copy(idProduit = "product1"), 1, {})
        repository.addProductToCart(defaultProduct.copy(idProduit = "product2"), 1, {})
        repository.addProductToCart(defaultProduct.copy(idProduit = "product3"), 2, {})
        repository.addProductToCart(defaultProduct.copy(idProduit = "product3"), -2, {})

        // When
        val items = repository.getAll(ITM)

        // Then
        Truth.assertThat(items).hasSize(2)
        Truth.assertThat(items).withPredicates()
            .contains { it is Item && it.product.idProduit == "product1" }
        Truth.assertThat(items).withPredicates()
            .contains { it is Item && it.product.idProduit == "product2" }
        Truth.assertThat(items).withPredicates()
            .doesNotContain { it is Item && it.product.idProduit == "product3" }
    }

    @Test
    fun should_create_dao_event_and_remove_quantity_when_delete_product() {
        // Given
        val currentQuantity = 3
        val event1 = snapshotEvent(
            defaultProduct.idProduit,
            "--private--data--",
            "________productGSON______",
            currentQuantity,
            true,
            12.7,
            System.currentTimeMillis()
        )
        val event2 = quantityEvent(
            "product2",
            "--private--data--",
            "________productGSON2______",
            1,
            System.currentTimeMillis()
        )
        given(dao.getAllEvents()).willReturn(Single.just(listOf(event1, event2)))
        given(converter.fromJson(eq(event1.productJson))).willReturn(defaultProduct)
        given(converter.fromJson(eq(event2.productJson))).willReturn(defaultProduct.copy(idProduit = "product2"))
        // When
        repository.delete(defaultProduct.idProduit, null)

        // Then
        verify(dao).insert(
            argThat {
                it.type == QUANTITY &&
                    it.productId == defaultProduct.idProduit &&
                    it.quantityDiff == -currentQuantity
            }
        )
        Truth.assertThat(repository[defaultProduct.idProduit]).isNull()
    }

    @Test
    fun should_get_snapshots_and_events_when_get_elements_for_sync() {
        // Given
        val lastSyncDate = now()
        val event1 = snapshotEvent(
            defaultProduct.idProduit,
            "--private--data--",
            "________productGSON______",
            1,
            true,
            12.7,
            System.currentTimeMillis()
        )
        val event2 = quantityEvent(
            "product2",
            "--private--data--",
            "________productGSON2______",
            1,
            System.currentTimeMillis()
        )
        given(dao.getAllEvents()).willReturn(Single.just(listOf(event1, event2)))
        given(dao.lastSnapshotDate).willReturn(lastSyncDate)
        given(dao.snapshotPrice).willReturn(1.0)
        given(converter.fromJson(any())).willReturn(defaultProduct)

        // When
        val test = repository.getElementsForSync(true).test()

        // Then
        test.assertValueCount(1)
            .check(0) { (snapshot, events) ->
                Truth.assertThat(snapshot!!.syncedItems).hasSize(1)
                Truth.assertThat(snapshot.syncedItems).withPredicates()
                    .contains { (it as SnapshotItem).productId == defaultProduct.idProduit }
                Truth.assertThat(snapshot.lastSyncDate).isEqualTo(lastSyncDate)

                Truth.assertThat(events).hasSize(1)
                Truth.assertThat(events).withPredicates()
                    .contains { (it as CartEvent).productId == "product2" }
            }
    }

    @Test
    fun should_squash_dao_contents_when_set_snapshot_after_sync() {
        // Given
        val lastSynchronizedDateTime = ZonedDateTime.now()
        val validatedEvent = CartEvent(
            12345L,
            "productId",
            "privateData",
            1,
            true,
            true,
            now(),
            CartEventType.QUANTITY,
            ""
        )
        val isUserConnected = true
        val isPresentAlcoholProduct = true
        val validatedItems = listOf(
            validatedEvent
        )
        val items = listOf(
            Item(defaultProduct, 1, acceptsSubstitution = true, isSynced = true)
        )
        val synchronizedItems = FilledSynchronizedItems(
            lastSynchronizedDateTime,
            items.toJavaArrayList(),
            null,
            null,
            true,
            127.5,
            emptyList(),
            emptyList(),
            conflict = mock(),
            lotProductsList = emptyList(),
            isPresentAlcoholProduct = isPresentAlcoholProduct
        )

        // When
        repository.setSnapshotAfterSync(
            validatedItems,
            synchronizedItems,
            isUserConnected,
            cartId = "CART_ID"
        )

        // FIXME also verify that contents of repository are up to date, and change is notified

        // Then
        verify(dao).replaceSnapshot(
            eq(listOf(12345L)),
            argThat { it.size == 1 && it[0].productId == defaultProduct.idProduit && it[0].type == SNAPSHOT },
            eq(lastSynchronizedDateTime),
            eq(true),
            eq(127.5),
            ArgumentMatchers.isNull(),
            eq(isUserConnected),
            eq("CART_ID"),
            eq(isPresentAlcoholProduct)
        )
    }

    @Test
    fun should_publish_an_event_when_data_was_added() {
        // Given

        // When
        val test = repository.changes.test()
        repository.addProductToCart(defaultProduct, 1, {})

        // Then
        test.assertValueCount(1)
    }

    @Test
    fun should_publish_an_comment_event() {
        // Given
        // When
        val test = repository.changes.test()
        repository.addOrUpdateComment(defaultProduct, comment = "test")
        // Then
        test.assertValueCount(1)
    }

    @Test
    fun should_publish_an_event_when_data_existed_and_was_deleted() {
        // Given
        val event = snapshotEvent(
            defaultProduct.idProduit,
            "--private--data--",
            "________productGSON______",
            1,
            true,
            12.7,
            System.currentTimeMillis()
        )
        given(dao.getAllEvents()).willReturn(Single.just(listOf(event)))
        given(converter.fromJson(eq(event.productJson))).willReturn(defaultProduct)

        // When
        val test = repository.changes.test()
        repository.delete(defaultProduct.idProduit, null)

        // Then
        test.assertValueCount(1)
    }

    @Test
    fun should_not_publish_an_event_when_data_did_not_exist_before_deletion() {
        // Given
        given(dao.getAllEvents()).willReturn(Single.just(emptyList()))

        // When
        val test = repository.changes.test()
        repository.delete(defaultProduct.idProduit, null)

        // Then
        test.assertValueCount(0)
    }

    @Test
    fun should_reload_snapshot_when_data_was_written_from_server() {
        // Given
        val event = snapshotEvent(
            defaultProduct.idProduit,
            "--private--data--",
            "________productGSON______",
            1,
            true,
            12.7,
            System.currentTimeMillis()
        )
        val isUserConnected = true
        given(dao.getAllEvents()).willReturn(
            Single.just(listOf(event)), // Before
            Single.just(emptyList()) // After
        )
        given(converter.fromJson(any())).willReturn(defaultProduct)

        // When
        val test = repository.changes.test()
        repository.setSnapshotAfterSync(emptyList(), Empty, isUserConnected)

        // Then
        assertThat(repository.getAll(ITM)).isEmpty()
        test.assertValueCount(1)
        verify(dao, twice()).getAllEvents()
    }

    @Test
    fun should_not_save_snapshot_when_not_connected() {
        // Given
        val event = snapshotEvent(
            defaultProduct.idProduit,
            "--private--data--",
            "________productGSON______",
            1,
            true,
            12.7,
            System.currentTimeMillis()
        )
        val isUserConnected = false
        given(dao.getAllEvents()).willReturn(
            Single.just(listOf(event)), // Before
            Single.just(listOf(event)) // After
        )
        given(converter.fromJson(any())).willReturn(defaultProduct)

        // When
        val test = repository.changes.test()
        repository.setSnapshotAfterSync(emptyList(), Empty, isUserConnected)

        // Then
        assertThat(repository.getAll(ITM).size).isEqualTo(1)
        test.assertValueCount(1)
        verify(dao, twice()).getAllEvents()
    }

    @Test
    fun should_have_an_empty_basket_when_data_is_dropped() {
        // Given
        given(dao.getAllEvents()).willReturn(Single.just(emptyList()))
        repository.addProductToCart(defaultProduct.copy(idProduit = "product1"), 1, {})
        repository.addProductToCart(defaultProduct.copy(idProduit = "product2"), 1, {})
        repository.addProductToCart(defaultProduct.copy(idProduit = "product3"), 2, {})
        repository.addProductToCart(defaultProduct.copy(idProduit = "product3"), 0, {})
        given(dao.clear()).willReturn(Completable.complete())

        // When
        val test = repository.changes.test()
        repository.drop().blockingAwait()

        // Then
        assertThat(repository["product1"]).isNull()
        assertThat(repository.getAll(ITM)).isEmpty()
        verify(dao).clear()
        test.assertValueCount(1)
    }

    @Test
    fun should_append_a_clear_event_when_clear_is_called_when_user_connected() {
        val isUserConnected = true
        // Given
        given(dao.getAllEvents()).willReturn(Single.just(emptyList()))
        repository.addProductToCart(defaultProduct.copy(idProduit = "product1"), 1, {})
        repository.addProductToCart(defaultProduct.copy(idProduit = "product2"), 1, {})
        repository.addProductToCart(defaultProduct.copy(idProduit = "product3"), 2, {})
        repository.addProductToCart(defaultProduct.copy(idProduit = "product3"), 0, {})

        // When
        val test = repository.changes.test()
        repository.clearBasketItm(isUserConnected)

        // Then
        assertThat(repository.getAll(ITM)).isEmpty()
        verify(dao).insert(argThat { it.type == CLEAR })
        test.assertValueCount(1)
    }

    @Test
    fun should_append_a_clear_event_when_clear_is_called_when_user_not_connected() {
        val isUserConnected = false
        // Given
        given(dao.getAllEvents()).willReturn(Single.just(emptyList()))
        repository.addProductToCart(defaultProduct.copy(idProduit = "product1"), 1, {})
        repository.addProductToCart(defaultProduct.copy(idProduit = "product2"), 1, {})
        repository.addProductToCart(defaultProduct.copy(idProduit = "product3"), 2, {})
        repository.addProductToCart(defaultProduct.copy(idProduit = "product3"), 0, {})

        // When
        val test = repository.changes.test()
        repository.clearBasketItm(isUserConnected)

        // Then
        assertThat(repository.getAll(ITM)).isEmpty()
        verify(dao).insert(argThat { it.type == CLEAR })
        test.assertValueCount(1)
    }

    @Test
    fun should_ignore_all_data_prior_to_clear_event_when_CLEAR_is_in_the_pipe() {
        // Given
        val event1 = snapshotEvent(
            defaultProduct.idProduit,
            "--private--data--",
            "________productGSON______",
            1,
            true,
            12.7,
            System.currentTimeMillis()
        )
        val event2 = quantityEvent(
            "product2",
            "--private--data--",
            "________productGSON2______",
            1,
            System.currentTimeMillis()
        )
        val event3 = clearEvent(System.currentTimeMillis())
        val event4 = event2.copy(quantityDiff = 3)

        given(dao.getAllEvents()).willReturn(Single.just(listOf(event1, event2, event3, event4)))
        given(converter.fromJson(eq(event1.productJson))).willReturn(defaultProduct)
        val product2 = defaultProduct.copy(idProduit = "product2")
        given(converter.fromJson(eq(event2.productJson))).willReturn(product2)

        // When
        val data = repository.getAll(ITM)

        // Then
        assertThat(data).hasSize(1)
        assertThat(data).withPredicates()
            .contains { it is Item && it.product == product2 && !it.isSynced }
    }

    @Test
    fun should_substitution_event_when_substitution_changed_and_quantity_did_not_change() {
        // Given
        val product = defaultProduct
        val event = snapshotEvent(
            defaultProduct.idProduit,
            "--private--data--",
            "________productGSON______",
            1,
            true,
            12.7,
            System.currentTimeMillis()
        )
        given(dao.getAllEvents()).willReturn(Single.just(listOf(event)))
        given(converter.fromJson(eq(event.productJson))).willReturn(product)

        // When
        repository.updateSubstitution(product, false, {})

        // Then
        assertThat(repository[product.idProduit]).isNotNull()
        assertThat(repository[product.idProduit]!!.quantityIncrementCount).isEqualTo(1)
        assertThat(repository[product.idProduit]!!.acceptsSubstitution).isFalse()

        verify(dao).insert(
            argThat {
                (
                    it.type == SUBSTITUTION &&
                        it.productId == defaultProduct.idProduit
                    ) &&
                    !it.acceptsSubstitution
            }
        )
    }

    @Test
    fun should_insert_new_event_when_cart_sustitution_change() {
        repository.updateCartSubstitution(true) {
            verify(dao).insert(
                argThat {
                    it.type == CART_SUBSTITUTION && it.acceptsSubstitution && it.productId == ""
                }
            )
        }
    }

    @Test
    fun should_read_substitution_events_when_initialization_contains_SUBSTITUTION() {
        // Given
        val event1 = snapshotEvent(
            defaultProduct.idProduit,
            "--private--data--",
            "________productGSON______",
            1,
            true,
            12.7,
            System.currentTimeMillis()
        )
        val event2 = quantityEvent(
            "product2",
            "--private--data--",
            "________productGSON2______",
            1,
            System.currentTimeMillis()
        )
        val event3 = substitutionEvent(
            "product2",
            "--private--data--",
            "________productGSON2______",
            false,
            System.currentTimeMillis()
        )

        given(dao.getAllEvents()).willReturn(Single.just(listOf(event1, event2, event3)))
        given(converter.fromJson(eq(event1.productJson))).willReturn(defaultProduct)
        val product2 = defaultProduct.copy(idProduit = "product2")
        given(converter.fromJson(eq(event2.productJson))).willReturn(product2)

        // When
        val allElements = repository.getAll(ITM).toList()

        // Then
        assertThat(allElements).hasSize(2)
        assertThat(allElements[0].isSynced).isTrue()
        assertThat(allElements[1].product).isEqualTo(product2)
        assertThat(allElements[1].acceptsSubstitution).isFalse()
        assertThat(allElements[1].isSynced).isFalse()
    }

    @Test
    fun should_get_valorisation_from_SNAPSHOT_when_item_is_snapshot() {
        // Given
        val event1 = snapshotEvent(
            defaultProduct.idProduit,
            "--private--data--",
            "________productGSON______",
            1,
            true,
            327.5,
            System.currentTimeMillis()
        )
        given(dao.getAllEvents()).willReturn(Single.just(listOf(event1)))
        given(converter.fromJson(eq(event1.productJson))).willReturn(defaultProduct)

        // When
        val element = repository[defaultProduct.idProduit]

        // Then
        assertThat(element).isNotNull()
        assertThat(element!!.price).isEqualTo(327.5)
    }

    @Test
    fun should_recompute_price_from_local_source_when_a_product_exists_on_both_SNAPSHOT_and_QUANTITY() {
        // Given
        val event1 = snapshotEvent(
            defaultProduct.idProduit,
            "--private--data--",
            "________productGSON______",
            2,
            true,
            327.5,
            System.currentTimeMillis()
        )
        val event2 = quantityEvent(
            defaultProduct.idProduit,
            "--private--data--",
            "________productGSON______",
            -1,
            System.currentTimeMillis()
        )
        given(dao.getAllEvents()).willReturn(Single.just(listOf(event1, event2)))
        given(converter.fromJson(eq(event1.productJson))).willReturn(defaultProduct)

        // When
        val firstItem = repository.getAll(ITM).first()

        // Then
        assertThat(firstItem.price).isEqualTo(defaultProduct.price) // And not "the price of the event1" + "the price of the event2"
        // SNAPSHOT price should be ignored whenever a quantity is changed locally
    }

    @Test
    fun should_get_snapshot_when_exists_in_dao() {
        // Given
        val product1 = defaultProduct
        val product2 = defaultProduct.copy(idProduit = "product2")
        val event1 = snapshotEvent(
            product1.idProduit,
            "--private--data--",
            "________productGSON1______",
            2,
            true,
            327.5,
            System.currentTimeMillis()
        )
        val event2 = snapshotEvent(
            product2.idProduit,
            "--private--data--",
            "________productGSON2______",
            1,
            true,
            12.5,
            System.currentTimeMillis()
        )

        given(converter.fromJson(eq(event1.productJson))).willReturn(product1)
        given(converter.fromJson(eq(event2.productJson))).willReturn(product2)

        given(dao.getAllEvents()).willReturn(Single.just(listOf(event1, event2)))
        val date = now()
        given(dao.lastSnapshotDate).willReturn(date)
        given(dao.snapshotPrice).willReturn(127.3)

        // When
        val snapshot = repository.snapshot

        // Then
        assertThat(snapshot).isNotNull()
        snapshot!!
        assertThat(snapshot.lastSyncDate).isEqualTo(date)
        assertThat(snapshot.price).isEqualTo(127.3)
        assertThat(snapshot.syncedItems).hasSize(2)
        assertThat(snapshot.syncedItems[0].productId).isEqualTo(product1.idProduit)
        assertThat(snapshot.syncedItems[1].productId).isEqualTo(product2.idProduit)
    }

    @Test
    fun should_get_cartId_from_DAO_when_it_exists() {
        // Given
        given(dao.cartId).willReturn("cartId")

        // When
        val cartId = repository.cartId

        // Then
        assertThat(cartId).isEqualTo("cartId")
    }

    @Test
    fun should_set_a_new_UUID_into_dao_when_it_is_not_present() {
        // Given
        given(dao.cartId).willReturn(null)
        // When
        val cartId = repository.cartId

        // Then
        assertThat(cartId).startsWith("Anonymous")
        verify(dao).cartId?.isNotEmpty()
    }

    @Test
    fun should_add_product_from_order_recap_in_memory_and_add_event_when_add_product_and_empty_cart() {
        // When
        repository.addProductToCart(defaultProduct, 1, {})

        // Then
        Truth.assertThat(repository[defaultProduct.idProduit]!!.product).isEqualTo(defaultProduct)
        verify(dao).insert(
            argThat {
                it.productId == defaultProduct.idProduit && it.quantityDiff == 1 && it.type == QUANTITY
            }
        )
    }

    @Test
    fun should_add_product_from_order_recap_in_memory_and_add_event_when_add_existing_product() {
        // When
        repository.addProductToCart(defaultProduct, 1, {})
        repository.addProductToCart(defaultProduct, 3, {})

        // Then
        Truth.assertThat(repository[defaultProduct.idProduit]!!.product).isEqualTo(defaultProduct)
        Truth.assertThat(repository[defaultProduct.idProduit]!!.quantityIncrementCount).isEqualTo(4)
        inOrder(dao) {
            verify(dao).insert(
                argThat {
                    it.productId == defaultProduct.idProduit && it.quantityDiff == 1 && it.type == QUANTITY
                }
            )
            verify(dao).insert(
                argThat {
                    it.productId == defaultProduct.idProduit && it.quantityDiff == 3 && it.type == QUANTITY
                }
            )
        }
    }

    @Test
    fun should_publish_an_event_when_data_was_added_from_recap() {
        // When
        val test = repository.changes.test()
        repository.addProductToCart(defaultProduct, 1, {})

        // Then
        test.assertValueCount(1)
    }
}
