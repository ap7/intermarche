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
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.safeGet
import com.intermarche.moninter.utils.toJavaArrayList
import io.reactivex.Single
import io.reactivex.subjects.PublishSubject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.isNull
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class ShoppingCartTest {

    @Mock
    lateinit var cartRepository: ShoppingCartRepository

    @Mock
    lateinit var syncer: ShoppingCartSyncer

    @Mock
    lateinit var userSession: UserSession

    @Mock
    lateinit var quantityUpdateUseCase: QuantityUpdateUseCase

    @Mock
    lateinit var sharedPreferences: SharedPreferences
    private val localShoppingCart by lazy {
        ShoppingCart(
            shoppingCartRepository = cartRepository,
            syncer = syncer,
            userSession = userSession,
            quantityUpdateUseCase = quantityUpdateUseCase,
            backgroundDispatcher = StandardTestDispatcher()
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
        // given(syncer.valorizationNeeded).willReturn(BehaviorSubject.createDefault(false))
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
    fun should_get_0_when_the_product_from_snapshot_was_removed() {
        // Given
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
