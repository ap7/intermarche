package com.intermarche.moninter.data.cart.newcart

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.cart.DaoCartEventType.CLEAR
import com.intermarche.moninter.data.cart.DaoCartEventType.COMMENT
import com.intermarche.moninter.data.cart.DaoCartEventType.QUANTITY
import com.intermarche.moninter.data.cart.DaoCartEventType.SNAPSHOT
import com.intermarche.moninter.data.cart.DaoCartEventType.SUBSTITUTION
import com.intermarche.moninter.data.cart.LocalShoppingCartDao
import com.intermarche.moninter.data.cart.LocalShoppingCartRepository
import com.intermarche.moninter.data.cart.MkpMalFormedDataException
import com.intermarche.moninter.data.cart.ProductToDatabaseEntityConverter
import com.intermarche.moninter.data.cart.quantityEvent
import com.intermarche.moninter.data.cart.snapshotEvent
import com.intermarche.moninter.data.cart.substitutionEvent
import com.intermarche.moninter.data.network.cart.newcart.CartApi
import com.intermarche.moninter.data.network.product.Data
import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.domain.cart.CartEvent
import com.intermarche.moninter.domain.cart.CartEventType
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.CatalogType.PDV
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SnapshotItem
import com.intermarche.moninter.domain.cart.SynchronizedItems.Cart
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType
import com.intermarche.moninter.domain.cart.SynchronizedItems.Empty
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.product.Delivery
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.Mode
import com.intermarche.moninter.domain.product.Ratings
import com.intermarche.moninter.domain.product.SimilarOffer
import com.intermarche.moninter.domain.product.Vendeur
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.tools.log.ExceptionReporter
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
import org.mockito.Mockito.isNull
import org.mockito.Mockito.verify
import org.mockito.internal.verification.Times
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.ZonedDateTime

@RunWith(MockitoJUnitRunner::class)
class LocalShoppingCartRepositoryV2Test {

    private val repository: LocalShoppingCartRepository by lazy {
        LocalShoppingCartRepository(
            dao = dao,
            productConverter = converter,
            isUserConnectedInit = true,
            onlinePreferences = mock(),
            cartApi = cartApi,
            exceptionReporter = exceptionReporter
        )
    }

    @Mock
    private lateinit var dao: LocalShoppingCartDao

    @Mock
    private lateinit var cartApi: CartApi

    @Mock
    private lateinit var converter: ProductToDatabaseEntityConverter

    @Mock
    private lateinit var uuid: UniqueIdGenerator

    @Mock
    private val sharedPreferences = mock<SharedPreferences>()

    private val exceptionReporter = mock<ExceptionReporter>()

    val domain = Data.Domain()
    private val defaultProduct = domain.puProduct
    private val defaultMkpProduct = domain.mkpProduct

    private val malformedSeller = Vendeur(
        id = null,
        name = "Boutique de test",
        ratings = Ratings(rate = 0.toFloat(), reviewsCount = 0),
        detailSeller = "https://int-mkt.mousquetaires.com/op/shops/Boutique de test-2000"
    )

    private val malformedOffer = SimilarOffer(
        bestOffer = true,
        itemId = "91156",
        itemParentId = "00cdc118-887e-4cf3-8320-5fa0cdd34e50",
        delivery = Delivery(
            label = "Livraisons",
            shippingPrice = 0.0,
            shippingMode = "5",
            modes = listOf(
                Mode(
                    isPriceFixed = null,
                    label = "Express",
                    code = "2",
                    price = null
                ),
                Mode(
                    isPriceFixed = null,
                    label = "Livraison au pied du domicile",
                    code = "3",
                    price = null
                ),
                Mode(
                    isPriceFixed = null,
                    label = "Livraison dans la pièce de votre choix",
                    code = "4",
                    price = null
                ),
                Mode(
                    isPriceFixed = null,
                    label = "Standard",
                    code = "5",
                    price = null
                ),
                Mode(
                    isPriceFixed = null,
                    label = "En magasin",
                    code = "RETPDV",
                    price = null
                )
            ),
            type = null
        ),
        offerId = "91156",
        price = 0.0,
        amount = 646.0,
        state = "Neuf",
        seller = malformedSeller,
        prixBarre = null,
        quantity = 0,
        stock = 5555,
        benefits = emptyList(),
        ecoparticipationDeee = null
    )

    @Before
    fun init() {
        FeatureFlippingLocal.init(sharedPreferences)
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getMkpV2Id()),
                any()
            )
        ).willReturn(true)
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
        given(dao.getSellerQuantityEvents(any())).willReturn(Single.just(emptyList()))
        ItmSchedulers.initForTests()
    }

    @Test
    fun should_add_product_in_memory_and_add_event_when_add_product_and_empty_cart() {
        // When
        repository.addProductToCart(defaultProduct, 1) {}

        // Then
        assertThat(repository[defaultProduct.getIdProduct()]!!.product).isEqualTo(defaultProduct)
        verify(dao).insert(
            argThat {
                it.productId == defaultProduct.idProduit && it.quantityDiff == 1 && it.type == QUANTITY &&
                    it.itemId == defaultProduct.itemId && it.itemParentId == defaultProduct.itemParentId &&
                    it.sellerId == ITM_SELLER_ID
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
        assertThat(repository[defaultMkpProduct.itemId!!, "91156"]!!.product).isEqualTo(
            defaultMkpProduct
        )
        verify(dao).insert(
            argThat {
                it.productId == defaultMkpProduct.idProduit && it.quantityDiff == 1 && it.type == QUANTITY &&
                    it.itemId == defaultMkpProduct.itemId && it.itemParentId == defaultMkpProduct.itemParentId &&
                    it.sellerId == "2000"
            }
        )
    }

    @Test
    fun should_add_mkp_product_in_memory_and_add_event_when_add_product_with_seller_null_and_empty_cart() {
        // Given
        val fakeProduct = defaultMkpProduct.copy(
            marketPlace = defaultMkpProduct.marketPlace?.copy(
                seller = malformedSeller,
                offers = listOf(malformedOffer)
            )
        )
        // When
        repository.addMkpProductToCart(
            fakeProduct,
            "91156",
            quantityDiff = 1,
            isUserConnected = false,
            onSuccess = {}
        )

        // Then
        assertThat(repository[fakeProduct.itemId!!, "91156"]).isNull()
        verify(dao).insert(
            argThat {
                it.productId == fakeProduct.idProduit && it.quantityDiff == 1 && it.type == QUANTITY &&
                    it.itemId == fakeProduct.itemId && it.itemParentId == fakeProduct.itemParentId &&
                    it.sellerId == null
            }
        )

        verify(exceptionReporter).reportException(
            argThat { it is MkpMalFormedDataException },
            isNull()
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
                    it.itemId == defaultProduct.itemId && it.itemParentId == defaultProduct.itemParentId &&
                    it.sellerId == ITM_SELLER_ID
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
        assertThat(repository[defaultProduct.getIdProduct()]!!.product).isEqualTo(defaultProduct)
        assertThat(repository[defaultProduct.getIdProduct()]!!.quantityIncrementCount).isEqualTo(3)
        inOrder(dao) {
            verify(dao).insert(
                argThat {
                    it.productId == defaultProduct.idProduit && it.itemId == defaultProduct.itemId && it.quantityDiff == 1 && it.type == QUANTITY && it.sellerId == ITM_SELLER_ID
                }
            )
            verify(dao).insert(
                argThat {
                    it.productId == defaultProduct.idProduit && it.itemId == defaultProduct.itemId && it.quantityDiff == 2 && it.type == QUANTITY && it.sellerId == ITM_SELLER_ID
                }
            )
        }
    }

    @Test
    fun should_add_product_in_memory_and_merge_new_event_with_old_one_ITM() {
        // Given
        given(dao.getSellerQuantityEvents(any())).willReturn(
            Single.just(emptyList()),
            Single.just(
                listOf(
                    quantityEvent(
                        productId = "3571492480009",
                        privateData = "private data",
                        productJson = "",
                        quantityDiff = 1,
                        date = 34,
                        itemId = "1516",
                        sellerId = ITM_SELLER_ID,
                        lastQuantity = 0
                    )
                )
            )
        )

        // When
        repository.addProductToCart(defaultProduct, 1, {})
        repository.addProductToCart(defaultProduct, 2) {}

        // Then
        assertThat(repository[defaultProduct.getIdProduct()]!!.product).isEqualTo(defaultProduct)
        assertThat(repository[defaultProduct.getIdProduct()]!!.quantityIncrementCount).isEqualTo(3)
        inOrder(dao) {
            verify(dao).insert(
                argThat {
                    it.productId == defaultProduct.idProduit && it.itemId == defaultProduct.itemId && it.quantityDiff == 1 && it.type == QUANTITY && it.sellerId == ITM_SELLER_ID && it.lastQuantity == 0
                }
            )
            verify(dao).updateEvent(
                argThat {
                    it.productId == defaultProduct.idProduit && it.itemId == defaultProduct.itemId && it.quantityDiff == 3 && it.type == QUANTITY && it.sellerId == ITM_SELLER_ID && it.lastQuantity == 0
                }
            )
        }
    }

    @Test
    fun should_update_mkp_product_in_memory_and_update_existing_event_with_new_one() {
        // Given
        given(dao.getSellerQuantityEvents(any())).willReturn(
            Single.just(emptyList()),
            Single.just(
                listOf(
                    quantityEvent(
                        productId = "00cdc118-887e-4cf3-8320-5fa0cdd34e50",
                        privateData = "private data",
                        productJson = "",
                        quantityDiff = 1,
                        date = 34,
                        itemId = "91156",
                        sellerId = "2000",
                        lastQuantity = 0
                    )
                )
            )
        )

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
        Truth.assertThat(repository[defaultMkpProduct.itemId!!, "91156"]!!.product)
            .isEqualTo(defaultMkpProduct)
        Truth.assertThat(repository[defaultMkpProduct.getIdProduct("91156"), "91156"]!!.quantityIncrementCount)
            .isEqualTo(3)
        inOrder(dao) {
            verify(dao).insert(
                argThat {
                    it.productId == defaultMkpProduct.idProduit && it.itemId == defaultMkpProduct.itemId && it.quantityDiff == 1 && it.type == QUANTITY && it.sellerId == "2000" && it.lastQuantity == 0
                }
            )
            verify(dao).updateEvent(
                argThat {
                    it.productId == defaultMkpProduct.idProduit && it.itemId == defaultMkpProduct.itemId && it.quantityDiff == 3 && it.type == QUANTITY && it.sellerId == "2000" && it.lastQuantity == 0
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
        Truth.assertThat(repository[defaultMkpProduct.itemId!!, "91156"]!!.product)
            .isEqualTo(defaultMkpProduct)
        Truth.assertThat(repository[defaultMkpProduct.getIdProduct("91156"), "91156"]!!.quantityIncrementCount)
            .isEqualTo(3)
        inOrder(dao) {
            verify(dao).insert(
                argThat {
                    it.productId == defaultMkpProduct.idProduit && it.itemId == defaultMkpProduct.itemId && it.quantityDiff == 1 && it.type == QUANTITY && it.sellerId == "2000"
                }
            )
            verify(dao).insert(
                argThat {
                    it.productId == defaultMkpProduct.idProduit && it.itemId == defaultMkpProduct.itemId && it.quantityDiff == 2 && it.type == QUANTITY && it.sellerId == "2000"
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
            System.currentTimeMillis(),
            catalog = PDV,
            sellerId = ITM_SELLER_ID,
            itemId = defaultProduct.itemId
        )
        given(dao.getAllEvents()).willReturn(Single.just(listOf(event)))
        given(converter.fromJson(eq(event.productJson))).willReturn(defaultProduct)

        // When
        val item = repository[defaultProduct.getIdProduct()]

        // Then
        Truth.assertThat(item).isNotNull()
        Truth.assertThat(item!!.product).isEqualTo(defaultProduct)
        Truth.assertThat(item.quantityIncrementCount).isEqualTo(2)
    }

    @Test
    fun should_have_empty_item_when_dao_event_remove_it() {
        // Given
        val event1 = quantityEvent(
            defaultProduct.idProduit,
            "--private--data--",
            "________productGSON______",
            2,
            System.currentTimeMillis(),
            itemId = defaultProduct.itemId
        )
        val event2 = quantityEvent(
            defaultProduct.idProduit,
            "--private--data--",
            "________productGSON______",
            -2,
            System.currentTimeMillis(),
            itemId = defaultProduct.itemId
        )
        given(dao.getAllEvents()).willReturn(Single.just(listOf(event1, event2)))

        // When
        val item = repository[defaultProduct.getIdProduct()]

        // Then
        Truth.assertThat(item).isNull()
    }

    @Test
    fun should_have_list_of_all_items_when_get_all() {
        // Given
        given(dao.getAllEvents()).willReturn(Single.just(emptyList()))
        repository.addProductToCart(defaultProduct.copy(itemId = "product1"), 1, {})
        repository.addProductToCart(defaultProduct.copy(itemId = "product2"), 1, {})
        repository.addProductToCart(defaultProduct.copy(itemId = "product3"), 2, {})
        repository.addProductToCart(defaultProduct.copy(itemId = "product3"), -2, {})

        // When
        val items = repository.getAll(ITM)

        // Then
        Truth.assertThat(items).hasSize(2)
        Truth.assertThat(items).withPredicates()
            .contains { it is Item && it.product.itemId == "product1" }
        Truth.assertThat(items).withPredicates()
            .contains { it is Item && it.product.itemId == "product2" }
        Truth.assertThat(items).withPredicates()
            .doesNotContain { it is Item && it.product.itemId == "product3" }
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
            System.currentTimeMillis(),
            itemId = defaultProduct.itemId
        )
        val event2 = quantityEvent(
            "product2",
            "--private--data--",
            "________productGSON2______",
            1,
            System.currentTimeMillis(),
            itemId = "product2"
        )
        given(dao.getAllEvents()).willReturn(Single.just(listOf(event1, event2)))
        given(converter.fromJson(eq(event1.productJson))).willReturn(defaultProduct)
        // When
        repository.delete(defaultProduct.getIdProduct(), null)

        // Then
        verify(dao).insert(
            argThat {
                it.type == QUANTITY &&
                    it.itemId == defaultProduct.itemId &&
                    it.quantityDiff == -currentQuantity
            }
        )
        Truth.assertThat(repository[defaultProduct.getIdProduct()]).isNull()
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
            System.currentTimeMillis(),
            itemId = defaultProduct.itemId
        )
        val event2 = quantityEvent(
            "product2",
            "--private--data--",
            "________productGSON2______",
            1,
            System.currentTimeMillis(),
            itemId = "product2"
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
                    .contains { (it as SnapshotItem).itemId == defaultProduct.itemId }
                Truth.assertThat(snapshot.lastSyncDate).isEqualTo(lastSyncDate)

                Truth.assertThat(events).hasSize(1)
                Truth.assertThat(events).withPredicates()
                    .contains { (it as CartEvent).itemId == "product2" }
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
            "",
            itemId = "productId"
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
            carts = listOf(
                Cart(
                    "cartID",
                    cartType = CartType.PDV,
                    items = items.toJavaArrayList(),
                    numberItems = 1,
                    amount = 127.5,
                    acceptsSubstitution = true,
                    seller = null,
                    conflict = null,
                    valorization = null,
                    animations = null,
                    lotProductsList = null
                )
            ),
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
            argThat { it.size == 1 && it[0].itemId == defaultProduct.itemId && it[0].type == SNAPSHOT },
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
            System.currentTimeMillis(),
            itemId = defaultProduct.itemId
        )
        given(dao.getAllEvents()).willReturn(Single.just(listOf(event)))
        given(converter.fromJson(eq(event.productJson))).willReturn(defaultProduct)

        // When
        val test = repository.changes.test()
        repository.delete(defaultProduct.getIdProduct(), null)

        // Then
        test.assertValueCount(1)
    }

    @Test
    fun should_not_publish_an_event_when_data_did_not_exist_before_deletion() {
        // Given
        given(dao.getAllEvents()).willReturn(Single.just(emptyList()))

        // When
        val test = repository.changes.test()
        repository.delete(defaultProduct.getIdProduct(), null)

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
            System.currentTimeMillis(),
            itemId = defaultProduct.itemId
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
            System.currentTimeMillis(),
            itemId = defaultProduct.itemId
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
        assertThat(repository.getAll(ITM).size).isEqualTo(0)
        assertThat(repository.snapshot).isNull()
        test.assertValueCount(1)
        verify(dao, twice()).getAllEvents()
    }

    @Test
    fun should_have_an_empty_basket_when_data_is_dropped() {
        // Given
        given(dao.getAllEvents()).willReturn(Single.just(emptyList()))
        repository.addProductToCart(defaultProduct.copy(itemId = "product1"), 1, {})
        repository.addProductToCart(defaultProduct.copy(itemId = "product2"), 1, {})
        repository.addProductToCart(defaultProduct.copy(itemId = "product3"), 2, {})
        repository.addProductToCart(defaultProduct.copy(itemId = "product3"), 0, {})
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
    fun should_append_a_clear_event_when_clear_is_called_when_user_connected_and_service_call_fails() {
        val isUserConnected = true
        // Given
        given(dao.getAllEvents()).willReturn(Single.just(emptyList()))
        repository.addProductToCart(defaultProduct.copy(itemId = "product1"), 1, {})
        repository.addProductToCart(defaultProduct.copy(itemId = "product2"), 1, {})
        repository.addProductToCart(defaultProduct.copy(itemId = "product3"), 2, {})
        repository.addProductToCart(defaultProduct.copy(itemId = "product3"), 0, {})
        given(cartApi.clearSellerCart(any(), any())).willAnswer { Completable.error(Throwable()) }

        // When
        val test = repository.changes.test()
        repository.clearSellerCart(isUserConnected, ITM_SELLER_ID).test()

        // Then
        assertThat(repository.getAll(ITM)).isEmpty()
        verify(dao).insertEvent(argThat { it.type == CLEAR })
        verify(dao).removeSellerEvents(ITM_SELLER_ID)
        test.assertValueCount(1)
    }

    @Test
    fun should_not_append_a_clear_event_when_clear_is_called_when_user_connected_and_service_call_succeeds() {
        val isUserConnected = true
        // Given
        given(dao.getAllEvents()).willReturn(Single.just(emptyList()))
        repository.addProductToCart(defaultProduct.copy(itemId = "product1"), 1, {})
        repository.addProductToCart(defaultProduct.copy(itemId = "product2"), 1, {})
        repository.addProductToCart(defaultProduct.copy(itemId = "product3"), 2, {})
        repository.addProductToCart(defaultProduct.copy(itemId = "product3"), 0, {})
        given(cartApi.clearSellerCart(any(), any())).willAnswer { Completable.complete() }

        // When
        val test = repository.changes.test()
        repository.clearSellerCart(isUserConnected, ITM_SELLER_ID).test()

        // Then
        assertThat(repository.getAll(ITM)).isEmpty()
        verify(dao, Times(3)).insert(argThat { it.type != CLEAR })
        verify(dao).removeSellerEvents(ITM_SELLER_ID)
        test.assertValueCount(1)
    }

    @Test
    fun should_not_append_a_clear_event_when_clear_is_called_when_user_not_connected() {
        val isUserConnected = false
        // Given
        given(dao.getAllEvents()).willReturn(Single.just(emptyList()))
        repository.addProductToCart(defaultProduct.copy(itemId = "product1"), 1, {})
        repository.addProductToCart(defaultProduct.copy(itemId = "product2"), 1, {})
        repository.addProductToCart(defaultProduct.copy(itemId = "product3"), 2, {})
        repository.addProductToCart(defaultProduct.copy(itemId = "product3"), 0, {})

        // When
        val test = repository.changes.test()
        repository.clearSellerCart(isUserConnected, ITM_SELLER_ID).test()

        // Then
        assertThat(repository.getAll(ITM)).isEmpty()
        verify(dao, Times(3)).insert(argThat { it.type == QUANTITY })
        verify(dao).removeSellerEvents(ITM_SELLER_ID)
        test.assertValueCount(1)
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
            System.currentTimeMillis(),
            itemId = defaultProduct.itemId
        )
        given(dao.getAllEvents()).willReturn(Single.just(listOf(event)))
        given(converter.fromJson(eq(event.productJson))).willReturn(product)

        // When
        repository.updateSubstitution(product, false, {})

        // Then
        assertThat(repository[product.getIdProduct()]).isNotNull()
        assertThat(repository[product.getIdProduct()]!!.quantityIncrementCount).isEqualTo(1)
        assertThat(repository[product.getIdProduct()]!!.acceptsSubstitution).isFalse()

        verify(dao).insert(
            argThat {
                (
                    it.type == SUBSTITUTION &&
                        it.itemId == defaultProduct.itemId
                    ) &&
                    !it.acceptsSubstitution
            }
        )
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
            System.currentTimeMillis(),
            catalog = PDV,
            itemId = defaultProduct.itemId
        )
        val event2 = quantityEvent(
            "product2",
            "--private--data--",
            "________productGSON2______",
            1,
            System.currentTimeMillis(),
            catalog = PDV,
            itemId = "product2"
        )
        val event3 = substitutionEvent(
            "product2",
            "--private--data--",
            "________productGSON2______",
            false,
            System.currentTimeMillis(),
            catalog = PDV,
            itemId = "product2"
        )

        given(dao.getAllEvents()).willReturn(Single.just(listOf(event1, event2, event3)))
        given(converter.fromJson(eq(event1.productJson))).willReturn(defaultProduct)
        val product2 = defaultProduct.copy(itemId = "product2")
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
            System.currentTimeMillis(),
            itemId = defaultProduct.itemId
        )
        given(dao.getAllEvents()).willReturn(Single.just(listOf(event1)))
        given(converter.fromJson(eq(event1.productJson))).willReturn(defaultProduct)

        // When
        val element = repository[defaultProduct.getIdProduct()]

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
            System.currentTimeMillis(),
            catalog = PDV,
            itemId = defaultProduct.itemId
        )
        val event2 = quantityEvent(
            defaultProduct.idProduit,
            "--private--data--",
            "________productGSON______",
            -1,
            System.currentTimeMillis(),
            catalog = PDV,
            itemId = defaultProduct.itemId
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
        val product2 = defaultProduct.copy(itemId = "product2")
        val event1 = snapshotEvent(
            product1.idProduit,
            "--private--data--",
            "________productGSON1______",
            2,
            true,
            327.5,
            System.currentTimeMillis(),
            itemId = product1.itemId
        )
        val event2 = snapshotEvent(
            product2.idProduit,
            "--private--data--",
            "________productGSON2______",
            1,
            true,
            12.5,
            System.currentTimeMillis(),
            itemId = product2.itemId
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
        assertThat(snapshot.syncedItems[0].itemId).isEqualTo(product1.itemId)
        assertThat(snapshot.syncedItems[1].itemId).isEqualTo(product2.itemId)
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
        assertThat(repository[defaultProduct.getIdProduct()]!!.product).isEqualTo(defaultProduct)
        verify(dao).insert(
            argThat {
                it.itemId == defaultProduct.itemId && it.quantityDiff == 1 && it.type == QUANTITY
            }
        )
    }

    @Test
    fun should_add_product_from_order_recap_in_memory_and_add_event_when_add_existing_product() {
        // When
        repository.addProductToCart(defaultProduct, 1, {})
        repository.addProductToCart(defaultProduct, 3, {})

        // Then
        assertThat(repository[defaultProduct.getIdProduct()]!!.product).isEqualTo(defaultProduct)
        assertThat(repository[defaultProduct.getIdProduct()]!!.quantityIncrementCount).isEqualTo(4)
        inOrder(dao) {
            verify(dao).insert(
                argThat {
                    it.itemId == defaultProduct.itemId && it.quantityDiff == 1 && it.type == QUANTITY
                }
            )
            verify(dao).insert(
                argThat {
                    it.itemId == defaultProduct.itemId && it.quantityDiff == 3 && it.type == QUANTITY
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
