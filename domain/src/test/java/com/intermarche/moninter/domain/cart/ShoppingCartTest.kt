package com.intermarche.moninter.domain.cart

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Data
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.computePrice
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.now
import io.reactivex.subjects.PublishSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.isNull
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class ShoppingCartTest {

    @Mock
    lateinit var cartRepository: ShoppingCartRepository

    @Mock
    lateinit var syncer: ShoppingCartSyncer

    @Mock
    lateinit var cartsSyncerJobsRepository: CartsSyncerJobsRepository

    @Mock
    lateinit var cartsSyncerUseCase: CartsSyncerUseCase

    @Mock
    lateinit var userSession: UserSession

    @Mock
    lateinit var sharedPreferences: SharedPreferences
    private val localShoppingCart by lazy {
        ShoppingCart(
            shoppingCartRepository = cartRepository,
            syncer = syncer,
            userSession = userSession,
            cartsSyncerJobsRepository = cartsSyncerJobsRepository,
            cartsSyncerUseCase = cartsSyncerUseCase,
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
            defaultProduct.copy(idProduit = "ean2", pricePerUnit = 5.0).toItem(quantity = 2),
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
            defaultProduct.copy(idProduit = "ean2", pricePerUnit = 5.0).toItem(quantity = 2),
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
            defaultProduct.copy(idProduit = "ean2").toItem(),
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
                .toItem(quantity = 2),
        )
        val laterAddedProduct = defaultProduct.copy(idProduit = "ean3").toItem(1)
        given(cartRepository.getAll(ITM)).willReturn(
            itemsFromRepository, // First call : items from repo
            itemsFromRepository + laterAddedProduct, // Second call : items + added product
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
                .toItem(quantity = 2),
        )
        given(cartRepository.getAll(ITM)).willReturn(
            itemsFromRepository, // First call : items from repo
            itemsFromRepository, // Second call : same items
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
                    SnapshotItem("ean2", "privateData", true, 1, 75.0, comment = ""),
                ),
                price = 175.0,
                detailsPaniers = null,
                acceptSubstitution = true,
            ),
        )

        // When
        val totalPrice = localShoppingCart.totalPriceItm

        // Then
        assertThat(totalPrice).isEqualTo(0.0)
    }

    @Test
    fun should_cart_substitution_reflect_repository() {
        given(cartRepository.cartSubstitution).willReturn(true)
        Truth.assertThat(localShoppingCart.isCartSubtitutionAccepted()).isTrue()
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
                SnapshotItem("ean1", "privateData", true, 2, 3.0, comment = "", itemId = "12345"),
                SnapshotItem("ean2", "privateData", true, 1, 2.0, comment = "", itemId = "678"),
            ),
            listOf(
                Item(
                    product = defaultProduct.copy(
                        idProduit = "ean1",
                        itemId = "12345",
                        initialPrice = 5.0,
                    ),
                    offerId = null,
                    comment = "",
                    isSynced = true,
                    acceptsSubstitution = true,
                    price = 3.0,
                    quantityIncrementCount = 3,
                ),
                Item(
                    product = defaultProduct.copy(
                        idProduit = "ean2",
                        itemId = "678",
                        initialPrice = 2.0,
                    ),
                    offerId = null,
                    comment = "",
                    isSynced = true,
                    acceptsSubstitution = true,
                    price = 2.0,
                    quantityIncrementCount = 2,
                ),
            ),
        )

        assertThat(verifiedPrice).isEqualTo(5.0)
    }

    @Test
    fun should_add_snapshot_price() {
        val verifiedPrice = localShoppingCart.verifiedPriceWithSnapshot(
            listOf(
                SnapshotItem("ean1", "privateData", true, 2, 3.0, comment = "", itemId = "12345"),
                SnapshotItem("ean2", "privateData", true, 1, 2.0, comment = "", itemId = "5678"),
            ),
            listOf(
                Item(
                    product = defaultProduct.copy(
                        idProduit = "ean1",
                        itemId = "12345",
                        initialPrice = 5.0,
                    ),
                    offerId = null,
                    comment = "",
                    isSynced = true,
                    acceptsSubstitution = true,
                    price = 5.0,
                    quantityIncrementCount = 5,
                ),
                Item(
                    product = defaultProduct.copy(
                        idProduit = "ean2",
                        itemId = "5678",
                        initialPrice = 2.0,
                    ),
                    offerId = null,
                    comment = "",
                    isSynced = true,
                    acceptsSubstitution = true,
                    price = 2.0,
                    quantityIncrementCount = 2,
                ),
            ),
        )

        assertThat(verifiedPrice).isEqualTo(7.0)
    }

    @Test
    fun should_throw_snapshot_less_count_error() {
        val verifiedPrice = try {
            localShoppingCart.verifiedPriceWithSnapshot(
                listOf(
                    SnapshotItem("ean1", "privateData", true, 2, 3.0, comment = "", itemId = "12345"),
                    SnapshotItem("ean2", "privateData", true, 1, 2.0, comment = "", itemId = "5678"),
                ),
                listOf(
                    Item(
                        product = defaultProduct.copy(
                            idProduit = "ean1",
                            itemId = "12345",
                            initialPrice = 5.0,
                        ),
                        offerId = null,
                        comment = "",
                        isSynced = true,
                        acceptsSubstitution = true,
                        price = 5.0,
                        quantityIncrementCount = 1,
                    ),
                    Item(
                        product = defaultProduct.copy(
                            idProduit = "ean2",
                            itemId = "5678",
                            initialPrice = 2.0,
                        ),
                        offerId = null,
                        comment = "",
                        isSynced = true,
                        acceptsSubstitution = true,
                        price = 2.0,
                        quantityIncrementCount = 2,
                    ),
                ),
            )
        } catch (e: Exception) {
            -1.0
        }
        assertThat(verifiedPrice).isEqualTo(-1.0)
    }
}

fun Product.toItem(
    quantity: Int = 1,
    acceptsSubstitution: Boolean = true,
    isSynced: Boolean = false,
    price: Double = this.computePrice(quantity),
) = Item(this, quantity, acceptsSubstitution, isSynced, price)
