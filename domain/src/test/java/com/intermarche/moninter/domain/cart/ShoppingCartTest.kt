package com.intermarche.moninter.domain.cart

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.cart.EmptyShoppingCartException
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems.Empty
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.product.Data
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.computePrice
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.safeGet
import com.intermarche.moninter.utils.toJavaArrayList
import io.reactivex.CompletableObserver
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import io.reactivex.subjects.PublishSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers
import org.mockito.Mock
import org.mockito.Mockito.isNull
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class ShoppingCartTest {

    @Mock
    lateinit var cartRepository: ShoppingCartRepository

    @Mock
    lateinit var syncer: ShoppingCartSyncer

    @Mock
    lateinit var userSession: UserSession

    @Mock
    lateinit var sharedPreferences: SharedPreferences
    private val localShoppingCart by lazy {
        ShoppingCart(
            shoppingCartRepository = cartRepository,
            syncer = syncer,
            userSession = userSession
        )
    }
    val syncCartAction = {
        localShoppingCart.syncCart()
    }
    private val defaultProduct = Data().puProduct

    /* *****************************************************
     * Add or update
     * *****************************************************/

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(sharedPreferences)
        given(syncer.valorizationNeeded).willReturn(BehaviorSubject.createDefault(false))
    }

    @Test
    fun should_send_negative_quantity_event_when_delete_item() {
        // Given
        val product = defaultProduct
        val item = Item(
            product = product,
            offerId = null,
            comment = "",
            isSynced = true,
            acceptsSubstitution = true,
            price = product.price,
            quantityIncrementCount = 2
        )

        // When
        localShoppingCart.delete(product, true, null, null)

        // Then
        verify(cartRepository).delete(
            eq(product.idProduit),
            ArgumentMatchers.isNull(),
            ArgumentMatchers.isNull()
        )
        verify(syncer).notifyChange()
    }

    @Test
    fun should_send_multiple_event_negative_quantity_event_when_delete_list() {
        // Given
        val product1 = defaultProduct.copy(idProduit = "ean1")
        val product2 = defaultProduct.copy(idProduit = "ean2")
        val item1 = Item(
            product1,
            price = product1.price,
            acceptsSubstitution = true,
            isSynced = true,
            comment = "",
            offerId = null,
            quantityIncrementCount = 2
        )
        val item2 = Item(
            product2,
            price = product2.price,
            acceptsSubstitution = true,
            isSynced = true,
            comment = "",
            offerId = null,
            quantityIncrementCount = 2
        )
        val item3 = Item(
            product2,
            price = product2.price,
            acceptsSubstitution = true,
            isSynced = true,
            comment = "",
            offerId = "09193",
            quantityIncrementCount = 2
        )

        // When
        localShoppingCart.delete(listOf(item1, item2, item3))

        // Then
        verify(cartRepository).delete(
            productId = eq(product1.idProduit),
            offerId = ArgumentMatchers.isNull(),
            onSuccess = ArgumentMatchers.argThat {
                it?.invoke()
                true
            }
        )
        verify(cartRepository).delete(
            eq(product2.idProduit),
            ArgumentMatchers.isNull(),
            ArgumentMatchers.argThat {
                it?.invoke()
                true
            }
        )
        verify(cartRepository).delete(
            eq(product2.idProduit),
            eq("09193"),
            ArgumentMatchers.argThat {
                it?.invoke()
                true
            }
        )
        verify(syncer, once()).notifyChange()
    }

    @Test
    fun should_send_multiple_event_negative_quantity_event_when_delete_list_and_notify_view() {
        // Given
        val product1 = defaultProduct.copy(idProduit = "ean1")
        val product2 = defaultProduct.copy(idProduit = "ean2")
        val item1 = Item(
            product1,
            price = product1.price,
            acceptsSubstitution = true,
            isSynced = true,
            comment = "",
            offerId = null,
            quantityIncrementCount = 2
        )
        val item2 = Item(
            product2,
            price = product2.price,
            acceptsSubstitution = true,
            isSynced = true,
            comment = "",
            offerId = null,
            quantityIncrementCount = 2
        )
        val item3 = Item(
            product2,
            price = product2.price,
            acceptsSubstitution = true,
            isSynced = true,
            comment = "",
            offerId = "09193",
            quantityIncrementCount = 2
        )
        val observer = mock<CompletableObserver>()
        given(syncer.forceSyncNow(eq(true))).willAnswer { Single.just((com.intermarche.moninter.domain.checkout.Data.filledSynchronizedItems)) }

        // When
        localShoppingCart.delete(listOf(item1, item2, item3), observer)

        // Then
        verify(cartRepository).delete(
            productId = eq(product1.idProduit),
            offerId = ArgumentMatchers.isNull(),
            onSuccess = ArgumentMatchers.argThat {
                it?.invoke()
                true
            }
        )
        verify(cartRepository).delete(
            eq(product2.idProduit),
            ArgumentMatchers.isNull(),
            ArgumentMatchers.argThat {
                it?.invoke()
                true
            }
        )
        verify(cartRepository).delete(
            eq(product2.idProduit),
            eq("09193"),
            ArgumentMatchers.argThat {
                it?.invoke()
                true
            }
        )
        verify(syncer, once()).forceSyncNow(eq(true))
        verify(observer, once()).onComplete()
    }

    @Test
    fun should_send_one_event_negative_quantity_event_when_delete_list_and_notify_view() {
        // Given
        val product1 = defaultProduct.copy(idProduit = "ean1")
        val observer = mock<CompletableObserver>()
        val item1 = Item(
            product1,
            price = product1.price,
            acceptsSubstitution = true,
            isSynced = true,
            comment = "",
            offerId = null,
            quantityIncrementCount = 2
        )
        // When
        localShoppingCart.delete(listOf(item1), observer = observer)
        given(syncer.forceSyncNow(eq(true))).willAnswer { Single.just(com.intermarche.moninter.domain.checkout.Data.filledSynchronizedItems) }

        // Then
        verify(cartRepository).delete(
            productId = eq(product1.idProduit),
            offerId = ArgumentMatchers.isNull(),
            onSuccess = ArgumentMatchers.argThat {
                it?.invoke()
                true
            }
        )

        verify(syncer, once()).forceSyncNow(eq(true))
        verify(observer, once()).onComplete()
    }

    @Test
    fun should_send_update_status_event_when_update_substitution_status() {
        // Given
        val product1 = defaultProduct
        val product2 = defaultProduct.copy(idProduit = "product2")

        given(cartRepository.get(product1.getIdProduct(), null)).willReturn(
            Item(
                product = product1,
                quantityIncrementCount = 3,
                acceptsSubstitution = true,
                isSynced = false
            )
        )
        given(cartRepository.get(product2.getIdProduct(), null)).willReturn(
            Item(
                product = product2,
                quantityIncrementCount = 3,
                acceptsSubstitution = true,
                isSynced = false
            )
        )
        val onSuccess: () -> Unit = {
        }

        // When
        localShoppingCart.updateSubstitutionStatus(
            listOf(
                product1.idProduit to false,
                product2.idProduit to true
            ),
            onSuccess
        )

        // Then

        verify(cartRepository).updateSubstitution(
            eq(product2),
            eq(true),
            ArgumentMatchers.isNotNull()
        )
    }

    @Test
    fun should_count_distinct_products_in_cart_when_count_unique() {
        // Given
        val itemsFromRepository = listOf(
            defaultProduct.copy(idProduit = "ean1", pricePerUnit = 10.0).toItem(quantity = 1),
            defaultProduct.copy(idProduit = "ean2", pricePerUnit = 5.0).toItem(quantity = 2)
        )
        given(cartRepository.getAll(ITM)).willReturn(itemsFromRepository)

        // When
        val countUnique = localShoppingCart.countUniqueItm

        // Then
        assertThat(countUnique).isEqualTo(2)
    }

    @Test
    fun should_count_total_products_in_cart_when_count_total() {
        // Given
        val itemsFromRepository = listOf(
            defaultProduct.copy(idProduit = "ean1", pricePerUnit = 10.0).toItem(quantity = 1),
            defaultProduct.copy(idProduit = "ean2", pricePerUnit = 5.0).toItem(quantity = 2)
        )
        given(cartRepository.getAll(ITM)).willReturn(itemsFromRepository)

        // When
        val countTotal = localShoppingCart.countUniqueItm

        // Then
        assertThat(countTotal).isEqualTo(2)
    }

    @Test
    fun should_have_flag_alcohol_when_alcohol_item() {
        // Given
        given(cartRepository.isPresentAlcoholProduct).willReturn(true)

        // When
        val isPresentAlcoholProduct = localShoppingCart.isPresentAlcoholProduct()

        // Then
        assertThat(isPresentAlcoholProduct).isTrue()
    }

    @Test
    fun should_not_have_flag_alcohol_when_no_alcohol_item() {
        // Given
        given(cartRepository.isPresentAlcoholProduct).willReturn(false)

        // When
        val isPresentAlcoholProduct = localShoppingCart.isPresentAlcoholProduct()

        // Then
        assertThat(isPresentAlcoholProduct).isFalse()
    }

    /* *****************************************************
     * Pass Through
     * *****************************************************/
    @Test
    fun should_delegate_to_local_repository_when_get_items() {
        // Given
        val itemsFromRepository = listOf(
            defaultProduct.copy(idProduit = "ean1").toItem(),
            defaultProduct.copy(idProduit = "ean2").toItem()
        )
        given(cartRepository.getAll(ITM)).willReturn(itemsFromRepository)

        // When
        val items = localShoppingCart.getItems()

        // Then
        assertThat(items).isEqualTo(itemsFromRepository)
    }

    @Test
    fun should_delegate_to_local_repository_when_get_item() {
        // Given
        val ean13 = "idProduit"
        val expectedItem = defaultProduct.toItem()
        given(cartRepository[eq(ean13), isNull()]).willReturn(expectedItem)

        // When
        val item = localShoppingCart[ean13]

        // Then
        assertThat(item).isEqualTo(expectedItem)
    }

    @Test
    fun should_return_all_cart_info_and_all_info_when_get_valorisation() {
        // Given
        val totalDiscount = 3.50
        val totalLoyaltyBenefit = 4.08
        val item1 = defaultProduct.copy(idProduit = "product1").toItem()
        val newListItems = listOf(item1)
        given(syncer.forceSyncNow(eq(true)))
            .willReturn(
                Single.just(
                    FilledSynchronizedItems(
                        lastSynchronizedDateTime = now(),
                        items = newListItems.toJavaArrayList(),
                        totalLoyaltyCardBenefit = totalLoyaltyBenefit,
                        totalDiscount = totalDiscount,
                        acceptsSubstitution = true,
                        amount = 10.2,
                        animations = emptyList(),
                        collectors = emptyList(),
                        conflict = mock()
                    )
                )
            )

        // When
        val test = localShoppingCart.syncForCheckout().test()
        val lastValorisationTest = localShoppingCart.lastValorisationITM

        // Then
        verify(syncer).forceSyncNow(eq(true))
        test.assertNoErrors()
            .assertComplete()
        Truth.assertThat(localShoppingCart.lastValorisationITM.isPresent).isTrue()
        Truth.assertThat(localShoppingCart.lastValorisationITM.get().totalDiscount)
            .isEqualTo(totalDiscount)
        Truth.assertThat(localShoppingCart.lastValorisationITM.get().totalLoyaltyBenefit)
            .isEqualTo(totalLoyaltyBenefit)
    }

    @Test
    fun should_return_cartEmptyException_when_cart_is_empty() {
        given(syncer.forceSyncNow(eq(true))).willReturn(Single.just(Empty))

        // When
        val test = localShoppingCart.syncForCheckout().test()

        // Then
        verify(syncer).forceSyncNow(eq(true))
        test.assertError(EmptyShoppingCartException::class.java)
    }

    @Test
    fun should_keep_only_relevant_items_when_syncingForCheckout() {

        val item1 =
            defaultProduct.copy(idProduit = "ean1").toItem(quantity = 0) // Item with quantity 0
        val item2 = defaultProduct.copy(idProduit = "ean2", isAvailableInStore = false)
            .toItem(quantity = 1) // Not available in store
        val item3 = defaultProduct.copy(idProduit = "ean3")
            .toItem(quantity = 1) // Normal product, will be kept
        val item4 = defaultProduct.copy(idProduit = "ean4", stock = 0)
            .toItem(quantity = 1) // No stock, will be kept

        val filledSynchronizedItems = FilledSynchronizedItems(
            lastSynchronizedDateTime = now(),
            items = listOf(item1, item2, item3, item4).toJavaArrayList(),
            totalLoyaltyCardBenefit = 1.0,
            acceptsSubstitution = true,
            totalDiscount = 2.0,
            amount = 3.0,
            animations = emptyList(),
            collectors = emptyList(),
            conflict = mock()
        )
        given(syncer.forceSyncNow(eq(true))).willReturn(Single.just(filledSynchronizedItems))

        // When
        val test = localShoppingCart.syncForCheckout().test()

        // Then
        verify(syncer).forceSyncNow(eq(true))
    }

    /* *********************************************
     * Observe
     * *********************************************/
    @Test
    fun should_observeItems_send_an_event_when_data_changed_on_repository_side() {
        // Given
        val itemsFromRepository = listOf(
            defaultProduct.copy(idProduit = "ean1", initialPrice = 10.0, benefits = emptyList())
                .toItem(quantity = 1),
            defaultProduct.copy(idProduit = "ean2", initialPrice = 5.0, benefits = emptyList())
                .toItem(quantity = 2)
        )
        val laterAddedProduct = defaultProduct.copy(idProduit = "ean3").toItem(1)
        given(cartRepository.getAll(ITM)).willReturn(
            itemsFromRepository, // First call : items from repo
            itemsFromRepository + laterAddedProduct // Second call : items + added product
        )
        val changes = PublishSubject.create<Optional<SynchronizedItems>>()
        given(cartRepository.changes).willReturn(changes)

        // When
        val test = localShoppingCart.observeItems(ITM).test()
        changes.onNext(empty())

        // Then
        test.assertValueCount(2)
            .assertValueAt(0) { it.size == 2 } // First event when data is created from DB
            .assertValueAt(1) { it.size == 3 } // Second event when data is inserted with addOrUpdate()
    }

    @Test
    fun should_observeItems_not_send_an_event_when_data_changed_on_repository_side_but_contents_are_the_same() {
        // Given
        val itemsFromRepository = listOf(
            defaultProduct.copy(idProduit = "ean1", initialPrice = 10.0, benefits = emptyList())
                .toItem(quantity = 1),
            defaultProduct.copy(idProduit = "ean2", initialPrice = 5.0, benefits = emptyList())
                .toItem(quantity = 2)
        )
        given(cartRepository.getAll(ITM)).willReturn(
            itemsFromRepository, // First call : items from repo
            itemsFromRepository // Second call : same items
        )
        val changes = PublishSubject.create<Optional<SynchronizedItems>>()
        given(cartRepository.changes).willReturn(changes)

        // When
        val test = localShoppingCart.observeItems(ITM).test()
        changes.onNext(empty())

        // Then
        test.assertValueCount(1)
            .assertValueAt(0) { it.size == 2 } // First event when data is created from DB
    }

    @Test
    fun should_insert_a_clear_event_when_clear_when_user_is_connected() {
        // Given
        given(userSession.isSignedIn()).willReturn(true)
        // When
        localShoppingCart.clearItm()

        // Then
        verify(cartRepository).clearBasketItm(userSession.isSignedIn())
        verify(syncer).notifyChange()
    }

    @Test
    fun should_insert_a_clear_event_when_clear_when_user_not_connected() {
        // Given
        given(userSession.isSignedIn()).willReturn(false)

        // When
        localShoppingCart.clearItm()

        // Then
        verify(cartRepository).clearBasketItm(userSession.isSignedIn())
    }

    @Test
    fun should_get_snapshot_price_when_all_products_are_synced() {
        // Given
        given(cartRepository.snapshot).willReturn(
            CartSnapshot(
                lastSyncDate = now(),
                syncedItems = listOf(
                    SnapshotItem("ean1", "privateData", true, 2, 3.0, comment = ""),
                    SnapshotItem("ean2", "privateData", true, 1, 2.0, comment = "")
                ),
                price = 175.0,
                detailsPaniers = null,
                acceptSubstitution = true
            )
        )
        given(cartRepository.getAll(ITM)).willReturn(
            listOf(
                defaultProduct.copy(idProduit = "ean1", initialPrice = 10.0, benefits = emptyList())
                    .toItem(quantity = 2, price = 20.0),
                defaultProduct.copy(idProduit = "ean2", initialPrice = 5.0, benefits = emptyList())
                    .toItem(quantity = 1, price = 5.0)
            )
        )
        given(userSession.isSignedIn()).willReturn(true)

        // When
        val totalPrice = localShoppingCart.totalPriceItm

        // Then
        assertThat(totalPrice).isEqualTo(175.0)
    }

    @Test
    fun should_append_local_product_prices_to_snapshot_when_a_product_was_added() {
        // Given
        given(cartRepository.getAll(ITM)).willReturn(
            listOf(
                defaultProduct.copy(idProduit = "ean1", initialPrice = 10.0, benefits = emptyList())
                    .toItem(quantity = 2),
                defaultProduct.copy(idProduit = "ean2", initialPrice = 5.0, benefits = emptyList())
                    .toItem(quantity = 1),
                defaultProduct.copy(idProduit = "ean3", initialPrice = 5.0, benefits = emptyList())
                    .toItem(quantity = 1, price = 84.0) // New item
            )
        )
        given(cartRepository.snapshot).willReturn(
            CartSnapshot(
                lastSyncDate = now(),
                syncedItems = listOf(
                    SnapshotItem("ean1", "privateData", true, 2, 2.0, comment = ""),
                    SnapshotItem("ean2", "privateData", true, 1, 1.0, comment = "")
                ),
                price = 175.0,
                detailsPaniers = null,
                acceptSubstitution = true
            )
        )
        given(userSession.isSignedIn()).willReturn(true)

        // When
        val totalPrice = localShoppingCart.totalPriceItm

        // Then
        assertThat(totalPrice).isEqualTo(175.0 /* Cart price */ + 84.0 /* Item3's price */)
    }

    @Test
    fun should_substract_snapshot_price_then_add_local_computed_item_price_when_a_quantity_was_added() {
        // Given
        given(cartRepository.getAll(ITM)).willReturn(
            listOf(
                defaultProduct.copy(idProduit = "ean1", initialPrice = 10.0, benefits = emptyList())
                    .toItem(quantity = 2), // 1 item more than in basket
                defaultProduct.copy(idProduit = "ean2", initialPrice = 5.0, benefits = emptyList())
                    .toItem(quantity = 1)
            )
        )
        given(cartRepository.snapshot).willReturn(
            CartSnapshot(
                lastSyncDate = now(),
                syncedItems = listOf(
                    SnapshotItem(
                        "ean1",
                        "privateData",
                        true,
                        1,
                        100.0,
                        comment = ""
                    ), // This price is important
                    SnapshotItem("ean2", "privateData", true, 1, 75.0, comment = "")
                ),
                price = 175.0, detailsPaniers = null, acceptSubstitution = true
            )
        )
        given(userSession.isSignedIn()).willReturn(true)

        // When
        val totalPrice = localShoppingCart.totalPriceItm

        // Then
        assertThat(totalPrice).isEqualTo(175.0 /* Cart price */ - 100.0 /* Item1's snapshot price */ + 2 * 10.0 /* Item 1 recomputed price */)
    }

    @Test
    fun should_get_0_when_the_product_from_snapshot_was_removed() {
        // Given
        given(cartRepository.getAll(ITM)).willReturn(emptyList())
        given(cartRepository.snapshot).willReturn(
            CartSnapshot(
                lastSyncDate = now(),
                syncedItems = listOf(
                    SnapshotItem("ean1", "privateData", true, 2, 100.0, comment = ""),
                    SnapshotItem("ean2", "privateData", true, 1, 75.0, comment = "")
                ),
                price = 175.0, detailsPaniers = null,
                acceptSubstitution = true
            )
        )

        // When
        val totalPrice = localShoppingCart.totalPriceItm

        // Then
        assertThat(totalPrice).isEqualTo(0.0)
    }

    @Test
    fun should_have_accepts_susbtitution_cart() {
        given(cartRepository.snapshot).willReturn(
            CartSnapshot(
                lastSyncDate = now(),
                syncedItems = listOf(
                    SnapshotItem(
                        "ean1",
                        "privateData",
                        true,
                        2,
                        1.0,
                        comment = "",
                        catalog = CatalogType.PDV
                    ),
                ),
                price = 175.0, detailsPaniers = null, acceptSubstitution = true
            )
        )
        given(cartRepository.getAll(ITM)).willReturn(
            listOf(
                Item(
                    defaultProduct,
                    2,
                    false,
                    true,
                    comment = "",
                    seller = SynchronizedItems.CartSeller(ITM_SELLER_ID, "itm")
                )
            )
        )
        Truth.assertThat(localShoppingCart.isCartSubtitutionAccepted().get()).isTrue()
    }

    @Test
    fun should_get_null_accepts_susbtitution_cart_when_all_cart_is_Mkp() {
        given(cartRepository.getAll(ITM)).willReturn(
            emptyList()
        )
        Truth.assertThat(localShoppingCart.isCartSubtitutionAccepted().safeGet()).isNull()
    }

    @Test
    fun should_recompute_total_price_when_at_least_1_item_from_snapshot_is_not_present_in_cart() {
        // Given
        given(cartRepository.snapshot).willReturn(
            CartSnapshot(
                lastSyncDate = now(),
                syncedItems = listOf(
                    SnapshotItem("ean1", "privateData", true, 2, 1.0, comment = ""),
                    SnapshotItem("ean2", "privateData", true, 1, 1.0, comment = ""),
                    SnapshotItem("ean3", "privateData", true, 1, 1.0, comment = "")
                ),
                price = 175.0, detailsPaniers = null, acceptSubstitution = true
            )
        )

        given(cartRepository.getAll(ITM)).willReturn(
            listOf(
                defaultProduct.copy(idProduit = "ean1", initialPrice = 10.0, benefits = emptyList())
                    .toItem(quantity = 1, price = 13.0), // 1 item less than in shapshot
                defaultProduct.copy(idProduit = "ean2", initialPrice = 5.0, benefits = emptyList())
                    .toItem(quantity = 1, price = 11.0),
                defaultProduct.copy(idProduit = "ean3", initialPrice = 5.0, benefits = emptyList())
                    .toItem(quantity = 1, price = 14.0)
            )
        )

        // When
        val totalPrice = localShoppingCart.totalPriceItm

        // Then
        assertThat(totalPrice).isEqualTo(
            13.0 + // Item1's price
                11.0 + // Item2's price
                14.0 // Item3's price
        )
    }

    @Test
    fun should_ignore_products_without_stock_when_counting_products_but_still_show_them_in_cart() {
        // Given
        given(cartRepository.snapshot).willReturn(null)
        given(cartRepository.getAll(ITM)).willReturn(
            listOf(
                defaultProduct.copy(idProduit = "ean1", stock = 0)
                    .toItem(quantity = 1, price = 13.0), // No stock
                defaultProduct.copy(idProduit = "ean2", stock = 1)
                    .toItem(quantity = 2, price = 11.0),
                defaultProduct.copy(idProduit = "ean3", stock = 9)
                    .toItem(quantity = 3, price = 14.0)
            )
        )

        // When
        val unique = localShoppingCart.countUniqueItm
        val totalPrice = localShoppingCart.totalPriceItm
        val items = localShoppingCart.getItems()

        // Then
        assertThat(unique).isEqualTo(2)
        assertThat(totalPrice).isEqualTo(25.0)
        assertThat(items).hasSize(3) // All items are present here !
    }

    @Test
    fun should_get_basket_ID_from_repository_when_requested() {
        // Given
        given(cartRepository.cartId).willReturn("myCartId")

        // When
        val cartId = localShoppingCart.cartId

        // Then
        assertThat(cartId).isEqualTo("myCartId")
    }

    @Test
    fun should_have_same_price() {
        defaultProduct.copy(idProduit = "ean1", initialPrice = 3.0, benefits = emptyList())
            .toItem(quantity = 1, price = 1.0)
        val verifiedPrice = localShoppingCart.verifiedPriceWithSnapshot(
            listOf(
                SnapshotItem("ean1", "privateData", true, 2, 3.0, comment = ""),
                SnapshotItem("ean2", "privateData", true, 1, 2.0, comment = "")
            ),
            listOf(
                Item(
                    product = defaultProduct.copy(idProduit = "ean1", initialPrice = 5.0),
                    offerId = null,
                    comment = "",
                    isSynced = true,
                    acceptsSubstitution = true,
                    price = 3.0,
                    quantityIncrementCount = 3
                ),
                Item(
                    product = defaultProduct.copy(idProduit = "ean2", initialPrice = 2.0),
                    offerId = null,
                    comment = "",
                    isSynced = true,
                    acceptsSubstitution = true,
                    price = 2.0,
                    quantityIncrementCount = 2
                )
            )
        )

        assertThat(verifiedPrice).isEqualTo(5.0)
    }

    @Test
    fun should_add_snapshot_price() {
        defaultProduct.copy(idProduit = "ean1", initialPrice = 3.0, benefits = emptyList())
            .toItem(quantity = 1, price = 1.0)
        val verifiedPrice = localShoppingCart.verifiedPriceWithSnapshot(
            listOf(
                SnapshotItem("ean1", "privateData", true, 2, 3.0, comment = ""),
                SnapshotItem("ean2", "privateData", true, 1, 2.0, comment = "")
            ),
            listOf(
                Item(
                    product = defaultProduct.copy(idProduit = "ean1", initialPrice = 5.0),
                    offerId = null,
                    comment = "",
                    isSynced = true,
                    acceptsSubstitution = true,
                    price = 5.0,
                    quantityIncrementCount = 5
                ),
                Item(
                    product = defaultProduct.copy(idProduit = "ean2", initialPrice = 2.0),
                    offerId = null,
                    comment = "",
                    isSynced = true,
                    acceptsSubstitution = true,
                    price = 2.0,
                    quantityIncrementCount = 2
                )
            )
        )

        assertThat(verifiedPrice).isEqualTo(7.0)
    }

    @Test
    fun should_throw_snapshot_less_count_error() {
        defaultProduct.copy(idProduit = "ean1", initialPrice = 3.0, benefits = emptyList())
            .toItem(quantity = 1, price = 1.0)
        val verifiedPrice = try {
            localShoppingCart.verifiedPriceWithSnapshot(
                listOf(
                    SnapshotItem("ean1", "privateData", true, 2, 3.0, comment = ""),
                    SnapshotItem("ean2", "privateData", true, 1, 2.0, comment = "")
                ),
                listOf(
                    Item(
                        product = defaultProduct.copy(idProduit = "ean1", initialPrice = 5.0),
                        offerId = null,
                        comment = "",
                        isSynced = true,
                        acceptsSubstitution = true,
                        price = 5.0,
                        quantityIncrementCount = 1
                    ),
                    Item(
                        product = defaultProduct.copy(idProduit = "ean2", initialPrice = 2.0),
                        offerId = null,
                        comment = "",
                        isSynced = true,
                        acceptsSubstitution = true,
                        price = 2.0,
                        quantityIncrementCount = 2
                    )
                )
            )
        } catch (e: Exception) {
            -1.0
        }
        assertThat(verifiedPrice).isEqualTo(-1.0)
    }
}

internal fun Product.toItem(
    quantity: Int = 1,
    acceptsSubstitution: Boolean = true,
    isSynced: Boolean = false,
    price: Double = this.computePrice(quantity)
) = Item(this, quantity, acceptsSubstitution, isSynced, price)
