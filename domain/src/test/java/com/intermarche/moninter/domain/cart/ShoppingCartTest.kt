package com.intermarche.moninter.domain.cart

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.cart.EmptyShoppingCartException
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems.Empty
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.product.Data
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.computePrice
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.check
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.twice
import com.intermarche.moninter.utils.withPredicates
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import io.reactivex.subjects.PublishSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class ShoppingCartTest {

    @Mock lateinit var cartRepository: ShoppingCartRepository
    @Mock lateinit var syncer: ShoppingCartSyncer

    private val localShoppingCart by lazy {
        ShoppingCart(shoppingCartRepository = cartRepository,
                     syncer = syncer)
    }

    private val defaultProduct = Data().puProduct

    /* *****************************************************
     * Add or update
     * *****************************************************/

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        given(syncer.valorizationNeeded).willReturn(BehaviorSubject.createDefault(false))
    }

    @Test
    fun should_persist_and_add_event_when_item_is_added() {
        //Given
        val product = defaultProduct

        //When
        localShoppingCart.addProductIntoCart(product, 1, true)

        //Then
        verify(cartRepository).addProductToCart(eq(product), eq(1), any())
        verify(syncer).notifyChange()
    }

    @Test
    fun should_update_an_item_with_quantity_difference_when_it_is_already_present() {
        //Given
        val product = defaultProduct

        //When
        localShoppingCart.addProductIntoCart(product, 3, true)

        //Then
        verify(cartRepository).addProductToCart(eq(product), eq(3), any())
        verify(syncer).notifyChange()
    }

    @Test
    fun should_send_negative_quantity_event_when_delete_item() {
        //Given
        val product = defaultProduct

        //When
        localShoppingCart.delete(product)

        //Then
        verify(cartRepository).delete(eq(product.ean13))
        verify(syncer).notifyChange()
    }


    @Test
    fun should_send_multiple_event_negative_quantity_event_when_delete_list() {
        //Given
        val product1 = defaultProduct.copy(ean13 = "ean1")
        val product2 = defaultProduct.copy(ean13 = "ean2")

        //When
        localShoppingCart.delete(listOf(product1, product2))

        //Then
        verify(cartRepository).delete(eq(product1.ean13))
        verify(cartRepository).delete(eq(product2.ean13))
        verify(syncer, twice()).notifyChange()
    }

    @Test
    fun should_send_update_status_event_when_update_substitution_status() {
        //Given
        val product1 = defaultProduct
        val product2 = defaultProduct.copy(ean13 = "product2")
        given(cartRepository[eq(product1.ean13)]).willReturn(Item(
                product = product1,
                quantityIncrementCount = 3,
                acceptsSubstitution = true,
                isSynced = false
        ))
        given(cartRepository[eq(product2.ean13)]).willReturn(Item(
                product = product2,
                quantityIncrementCount = 3,
                acceptsSubstitution = true,
                isSynced = false
        ))

        //When
        localShoppingCart.updateSubstitutionStatus(listOf(product1.ean13 to false, product2.ean13 to true))

        //Then
        verify(cartRepository).addProductToCart(eq(product1), eq(3), eq(false))
        verify(cartRepository).addProductToCart(eq(product2), eq(3), eq(true))

        verify(syncer, once()).notifyChange()
    }

    @Test
    fun should_count_distinct_products_in_cart_when_count_unique() {
        // Given
        val itemsFromRepository = listOf(
                defaultProduct.copy(ean13 = "ean1", pricePerUnit = 10.0).toItem(quantity = 1),
                defaultProduct.copy(ean13 = "ean2", pricePerUnit = 5.0).toItem(quantity = 2)
        )
        given(cartRepository.getAll()).willReturn(itemsFromRepository)

        // When
        val countUnique = localShoppingCart.countUnique

        // Then
        assertThat(countUnique).isEqualTo(2)
    }

    @Test
    fun should_count_total_products_in_cart_when_count_total() {
        // Given
        val itemsFromRepository = listOf(
                defaultProduct.copy(ean13 = "ean1", pricePerUnit = 10.0).toItem(quantity = 1),
                defaultProduct.copy(ean13 = "ean2", pricePerUnit = 5.0).toItem(quantity = 2)
        )
        given(cartRepository.getAll()).willReturn(itemsFromRepository)

        // When
        val countTotal = localShoppingCart.countTotal

        // Then
        assertThat(countTotal).isEqualTo(3)
    }

    /* *****************************************************
     * Pass Through
     * *****************************************************/
    @Test
    fun should_delegate_to_local_repository_when_get_items() {
        //Given
        val itemsFromRepository = listOf(
                defaultProduct.copy(ean13 = "ean1").toItem(),
                defaultProduct.copy(ean13 = "ean2").toItem()
        )
        given(cartRepository.getAll()).willReturn(itemsFromRepository)

        //When
        val items = localShoppingCart.getItems()

        //Then
        assertThat(items).isEqualTo(itemsFromRepository)
    }

    @Test
    fun should_delegate_to_local_repository_when_get_item() {
        //Given
        val ean13 = "ean13"
        val expectedItem = defaultProduct.toItem()
        given(cartRepository[eq(ean13)]).willReturn(expectedItem)

        //When
        val item = localShoppingCart[ean13]

        //Then
        assertThat(item).isEqualTo(expectedItem)
    }

    @Test
    fun should_return_all_cart_info_and_all_info_when_get_valorisation() {
        //Given
        val totalDiscount = 3.50
        val totalLoyaltyBenefit = 4.08
        val item1 = defaultProduct.copy(ean13 = "product1").toItem()
        val newListItems = listOf(item1)
        given(syncer.forceSyncNow(eq(true)))
                .willReturn(Single.just(FilledSynchronizedItems(lastSynchronizedDateTime = now(),
                                                                items = newListItems,
                                                                totalLoyaltyCardBenefit = totalLoyaltyBenefit,
                                                                totalDiscount = totalDiscount,
                                                                acceptsSubstitution = true,
                                                                amount = 10.2,
                                                                animations = emptyList()
                )))


        //When
        val test = localShoppingCart.syncForCheckout().test()
        val lastValorisationTest = localShoppingCart.lastValorisation.test()

        //Then
        verify(syncer).forceSyncNow(eq(true))
        test.assertNoErrors()
                .assertComplete()
        lastValorisationTest.assertValue { preOrderStatus -> preOrderStatus.isPresent }
                            .assertValue { preOrderStatus -> preOrderStatus.get().totalDiscount == totalDiscount }
                            .assertValue { preOrderStatus -> preOrderStatus.get().totalLoyaltyBenefit == totalLoyaltyBenefit }

    }

    @Test
    fun should_return_cartEmptyException_when_cart_is_empty() {
        given(syncer.forceSyncNow(eq(true))).willReturn(Single.just(Empty))

        //When
        val test = localShoppingCart.syncForCheckout().test()

        //Then
        verify(syncer).forceSyncNow(eq(true))
        test.assertError(EmptyShoppingCartException::class.java)
    }

    @Test
    fun should_keep_only_relevant_items_when_syncingForCheckout() {

        val item1 = defaultProduct.copy(ean13 = "ean1").toItem(quantity = 0) // Item with quantity 0
        val item2 = defaultProduct.copy(ean13 = "ean2", isAvailableInStore = false).toItem(quantity = 1) // Not available in store
        val item3 = defaultProduct.copy(ean13 = "ean3").toItem(quantity = 1) // Normal product, will be kept
        val item4 = defaultProduct.copy(ean13 = "ean4", stock = 0).toItem(quantity = 1) // No stock, will be kept

        val filledSynchronizedItems = FilledSynchronizedItems(lastSynchronizedDateTime = now(),
                                                              items = listOf(item1, item2, item3, item4),
                                                              totalLoyaltyCardBenefit = 1.0,
                                                              acceptsSubstitution = true,
                                                              totalDiscount = 2.0,
                                                              amount = 3.0,
                                                              animations = emptyList())
        given(syncer.forceSyncNow(eq(true))).willReturn(Single.just(filledSynchronizedItems))

        //When
        val test = localShoppingCart.syncForCheckout().test()
        val lastValorisationTest = localShoppingCart.lastValorisation.test()

        //Then
        verify(syncer).forceSyncNow(eq(true))
        lastValorisationTest.check(0) { status ->
            assertThat(status.get().items).hasSize(2)
            assertThat(status.get().items).withPredicates().contains { it is Item && it.product.ean13 == "ean3" }
            assertThat(status.get().items).withPredicates().contains { it is Item && it.product.ean13 == "ean4" }
        }
    }

    /* *********************************************
     * Observe
     * *********************************************/
    @Test
    fun should_observeItems_send_an_event_when_data_changed_on_repository_side() {
        // Given
        val itemsFromRepository = listOf(
                defaultProduct.copy(ean13 = "ean1", initialPrice = 10.0, benefits = emptyList()).toItem(quantity = 1),
                defaultProduct.copy(ean13 = "ean2", initialPrice = 5.0, benefits = emptyList()).toItem(quantity = 2)
        )
        val laterAddedProduct = defaultProduct.copy(ean13 = "ean3").toItem(1)
        given(cartRepository.getAll()).willReturn(
                itemsFromRepository,                            // First call : items from repo
                itemsFromRepository + laterAddedProduct  // Second call : items + added product
        )
        val changes = PublishSubject.create<Unit>()
        given(cartRepository.changes).willReturn(changes)

        // When
        val test = localShoppingCart.observeItems().test()
        changes.onNext(Unit)

        // Then
        test.assertValueCount(2)
                .assertValueAt(0) { it.size == 2 } // First event when data is created from DB
                .assertValueAt(1) { it.size == 3 } // Second event when data is inserted with addOrUpdate()

    }

    @Test
    fun should_observeItems_not_send_an_event_when_data_changed_on_repository_side_but_contents_are_the_same() {
        // Given
        val itemsFromRepository = listOf(
                defaultProduct.copy(ean13 = "ean1", initialPrice = 10.0, benefits = emptyList()).toItem(quantity = 1),
                defaultProduct.copy(ean13 = "ean2", initialPrice = 5.0, benefits = emptyList()).toItem(quantity = 2)
        )
        given(cartRepository.getAll()).willReturn(
                itemsFromRepository,    // First call : items from repo
                itemsFromRepository     // Second call : same items
        )
        val changes = PublishSubject.create<Unit>()
        given(cartRepository.changes).willReturn(changes)

        // When
        val test = localShoppingCart.observeItems().test()
        changes.onNext(Unit)

        // Then
        test.assertValueCount(1)
                .assertValueAt(0) { it.size == 2 } // First event when data is created from DB

    }

    @Test
    fun should_insert_a_clear_event_when_clear() {
        // Given

        // When
        localShoppingCart.clear()

        // Then
        verify(cartRepository).clearBasket()
        verify(syncer).notifyChange()

    }

    @Test
    fun should_get_snapshot_price_when_all_products_are_synced() {
        // Given
        given(cartRepository.snapshot).willReturn(CartSnapshot(
                lastSyncDate = now(),
                syncedItems = listOf(
                        SnapshotItem("ean1", "privateData", true, 2, 3.0,comment = ""),
                        SnapshotItem("ean2", "privateData", true, 1, 2.0,comment = "")
                ),
                price = 175.0))
        given(cartRepository.getAll()).willReturn(
                listOf(
                        defaultProduct.copy(ean13 = "ean1", initialPrice = 10.0, benefits = emptyList()).toItem(quantity = 2, price = 20.0),
                        defaultProduct.copy(ean13 = "ean2", initialPrice = 5.0, benefits = emptyList()).toItem(quantity = 1, price = 5.0)
                )
        )

        // When
        val totalPrice = localShoppingCart.totalPrice

        // Then
        assertThat(totalPrice).isEqualTo(175.0)

    }

    @Test
    fun should_append_local_product_prices_to_snapshot_when_a_product_was_added() {
        // Given
        given(cartRepository.getAll()).willReturn(listOf(
                defaultProduct.copy(ean13 = "ean1", initialPrice = 10.0, benefits = emptyList()).toItem(quantity = 2),
                defaultProduct.copy(ean13 = "ean2", initialPrice = 5.0, benefits = emptyList()).toItem(quantity = 1),
                defaultProduct.copy(ean13 = "ean3", initialPrice = 5.0, benefits = emptyList()).toItem(quantity = 1, price = 84.0) // New item
        ))
        given(cartRepository.snapshot).willReturn(CartSnapshot(
                lastSyncDate = now(),
                syncedItems = listOf(
                        SnapshotItem("ean1", "privateData", true, 2, 2.0,comment = ""),
                        SnapshotItem("ean2", "privateData", true, 1, 1.0,comment = "")
                ),
                price = 175.0))

        // When
        val totalPrice = localShoppingCart.totalPrice

        // Then
        assertThat(totalPrice).isEqualTo(175.0 /* Cart price */ + 84.0 /* Item3's price */)
    }

    @Test
    fun should_substract_snapshot_price_then_add_local_computed_item_price_when_a_quantity_was_added() {
        // Given
        given(cartRepository.getAll()).willReturn(listOf(
                defaultProduct.copy(ean13 = "ean1", initialPrice = 10.0, benefits = emptyList()).toItem(quantity = 2), // 1 item more than in basket
                defaultProduct.copy(ean13 = "ean2", initialPrice = 5.0, benefits = emptyList()).toItem(quantity = 1)
        ))
        given(cartRepository.snapshot).willReturn(CartSnapshot(
                lastSyncDate = now(),
                syncedItems = listOf(
                        SnapshotItem("ean1", "privateData", true, 1, 100.0,comment = ""),// This price is important
                        SnapshotItem("ean2", "privateData", true, 1, 75.0,comment = "")
                ),
                price = 175.0))

        // When
        val totalPrice = localShoppingCart.totalPrice

        // Then
        assertThat(totalPrice).isEqualTo(175.0 /* Cart price */ - 100.0 /* Item1's snapshot price */ + 2 * 10.0 /* Item 1 recomputed price */)
    }


    @Test
    fun should_get_0_when_the_product_from_snapshot_was_removed() {
        // Given
        given(cartRepository.getAll()).willReturn(emptyList())
        given(cartRepository.snapshot).willReturn(CartSnapshot(
                lastSyncDate = now(),
                syncedItems = listOf(
                        SnapshotItem("ean1", "privateData", true, 2, 100.0,comment = ""),
                        SnapshotItem("ean2", "privateData", true, 1, 75.0,comment = "")
                ),
                price = 175.0))

        // When
        val totalPrice = localShoppingCart.totalPrice

        // Then
        assertThat(totalPrice).isEqualTo(0.0)
    }

    @Test
    fun should_recompute_total_price_when_at_least_1_item_from_snapshot_is_not_present_in_cart() {
        // Given
        given(cartRepository.snapshot).willReturn(CartSnapshot(
                lastSyncDate = now(),
                syncedItems = listOf(
                        SnapshotItem("ean1", "privateData", true, 2, 1.0,comment = ""),
                        SnapshotItem("ean2", "privateData", true, 1, 1.0,comment = ""),
                        SnapshotItem("ean3", "privateData", true, 1, 1.0,comment = "")
                ),
                price = 175.0))

        given(cartRepository.getAll()).willReturn(listOf(
                defaultProduct.copy(ean13 = "ean1", initialPrice = 10.0, benefits = emptyList()).toItem(quantity = 1, price = 13.0), // 1 item less than in shapshot
                defaultProduct.copy(ean13 = "ean2", initialPrice = 5.0, benefits = emptyList()).toItem(quantity = 1, price = 11.0),
                defaultProduct.copy(ean13 = "ean3", initialPrice = 5.0, benefits = emptyList()).toItem(quantity = 1, price = 14.0)
        ))

        // When
        val totalPrice = localShoppingCart.totalPrice

        // Then
        assertThat(totalPrice).isEqualTo(13.0 // Item1's price
                                                 + 11.0  // Item2's price
                                                 + 14.0 // Item3's price
        )
    }

    @Test
    fun should_ignore_products_without_stock_when_counting_products_but_still_show_them_in_cart() {
        // Given
        given(cartRepository.snapshot).willReturn(null)
        given(cartRepository.getAll()).willReturn(listOf(
                defaultProduct.copy(ean13 = "ean1", stock = 0).toItem(quantity = 1, price = 13.0),// No stock
                defaultProduct.copy(ean13 = "ean2", stock = 1).toItem(quantity = 2, price = 11.0),
                defaultProduct.copy(ean13 = "ean3", stock = 9).toItem(quantity = 3, price = 14.0)
        ))

        // When
        val unique = localShoppingCart.countUnique
        val total = localShoppingCart.countTotal
        val totalPrice = localShoppingCart.totalPrice
        val items = localShoppingCart.getItems()

        // Then
        assertThat(unique).isEqualTo(2)
        assertThat(total).isEqualTo(5)
        assertThat(totalPrice).isEqualTo(25.0)
        assertThat(items).hasSize(3) // All items are present here !

    }

    @Test
    fun should_ignore_products_unavailable_in_this_store_when_counting_or_showing_items() {
        // Given
        given(cartRepository.snapshot).willReturn(null)
        given(cartRepository.getAll()).willReturn(listOf(
                defaultProduct.copy(ean13 = "ean1", isAvailableInStore = false).toItem(quantity = 1, price = 13.0),// No stock
                defaultProduct.copy(ean13 = "ean2", isAvailableInStore = true).toItem(quantity = 2, price = 11.0),
                defaultProduct.copy(ean13 = "ean3", isAvailableInStore = true).toItem(quantity = 3, price = 14.0)
        ))

        // When
        val unique = localShoppingCart.countUnique
        val total = localShoppingCart.countTotal
        val totalPrice = localShoppingCart.totalPrice
        val items = localShoppingCart.getItems()

        // Then
        assertThat(unique).isEqualTo(2)
        assertThat(total).isEqualTo(5)
        assertThat(totalPrice).isEqualTo(25.0)
        assertThat(items).hasSize(2)
        assertThat(items).withPredicates().doesNotContain { it is Item && it.product.ean13 == "ean1" }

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

}

internal fun Product.toItem(quantity: Int = 1, acceptsSubstitution: Boolean = true, isSynced: Boolean = false, price: Double = this.computePrice(quantity)) = Item(this, quantity, acceptsSubstitution, isSynced, price)