package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.cart.Data as CartData
import com.intermarche.moninter.domain.store.Data
import com.intermarche.moninter.domain.store.storeFixtureLegacy
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.subjects.BehaviorSubject
import io.reactivex.subjects.PublishSubject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class CartsStateUseCaseTest {

    @OptIn(ExperimentalCoroutinesApi::class)
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    private val testDispatcher = UnconfinedTestDispatcher()

    private val shoppingCartRepository: ShoppingCartRepository = mock()
    private val storesManager: UserStoresManager = mock()

    private val storeStatusSubject = BehaviorSubject.create<StoreStatus>()
    private val shoppingCartChangesSubject = PublishSubject.create<Optional<SynchronizedItems>>()

    lateinit var useCase: CartsStateUseCase

    @Before
    fun before() {
        ItmSchedulers.initForTests()

        given(storesManager.observeStoreStatus()).willReturn(storeStatusSubject)
        given(shoppingCartRepository.changes).willReturn(shoppingCartChangesSubject)

        useCase = CartsStateUseCase(
            shoppingCartRepository = shoppingCartRepository,
            storesManager = storesManager,
            appScope = TestScope(testDispatcher)
        )
    }

    // Default value is emptyCart ??
    @Test
    fun should_emtpyt_be_default_value() = runTest {
        // Given
        // When
        val res = useCase.cartsState.value

        // Then
        assertEquals(CartsState.EmptyCart, res)
    }

    @Test
    fun should_emit_unavailable_cart_model() = runTest(testDispatcher) {
        // Given
        val store = Data.store.copy(eCommerceServices = emptyList())
        storeStatusSubject.onNext(StorePresent(store))

        // When
        val res = useCase.cartsState.first()

        // Then
        assertEquals(CartsState.UnavailableCart, res)
    }

    @Test
    fun should_emit_unavailable_cart_model_when_store_not_found() = runTest(testDispatcher) {
        // When
        storeStatusSubject.onNext(UserShouldChoose)

        // When
        val res = useCase.cartsState.first()

        // Then
        assertEquals(CartsState.UnavailableCart, res)
    }

    @Test
    fun should_emit_empty_cart_model() = runTest(testDispatcher) {
        // Given
        storeStatusSubject.onNext(StorePresent(storeFixtureLegacy.copy(eCommerceServices = listOf(mock()))))

        given(shoppingCartRepository.getTotalItems()).willReturn(0)

        // When
        val res = useCase.cartsState.first()

        // Then
        assertEquals(CartsState.EmptyCart, res)
    }

    @Test
    fun should_emit_filled_cart_snapshot_price() = runTest(testDispatcher) {
        // Given
        val itemsCount = 1
        val price = 12.3

        val items = listOf(CartData.cartItem)
        val snapshotItems = items.map { item ->
            SnapshotItem(
                productId = item.product.idProduit,
                itemId = item.product.itemId ?: "",
                privateData = item.product.privateData ?: "",
                acceptSubstitution = item.acceptsSubstitution,
                quantity = item.quantityIncrementCount,
                price = item.price,
                comment = ""
            )
        }

        given(shoppingCartRepository.getTotalItems()).willReturn(itemsCount)

        val snapshot: CartSnapshot = mock()
        given(snapshot.price).willReturn(price)
        given(snapshot.syncedItems).willReturn(snapshotItems)
        given(shoppingCartRepository.snapshot).willReturn(snapshot)

        given(shoppingCartRepository.getAll(CartType.ALL)).willReturn(items)

        storeStatusSubject.onNext(StorePresent(storeFixtureLegacy.copy(eCommerceServices = listOf(mock()))))

        // When
        val res = useCase.cartsState.first()

        // Then
        assertEquals(CartsState.FilledCart(balance = price, itemsCount = itemsCount), res)
    }

    @Test
    fun should_emit_filled_cart_anonymous() = runTest(testDispatcher) {
        // Given
        val itemsCount = 1
        val price = 12.3

        val items = listOf(CartData.cartItem.copy(price = price))

        given(shoppingCartRepository.getTotalItems()).willReturn(itemsCount)

        given(shoppingCartRepository.getAll(CartType.ALL)).willReturn(items)

        storeStatusSubject.onNext(StorePresent(storeFixtureLegacy.copy(eCommerceServices = listOf(mock()))))

        // When
        val res = useCase.cartsState.first()

        // Then
        assertEquals(CartsState.FilledCart(balance = price, itemsCount = itemsCount), res)
    }

    @Test
    fun should_emit_filled_cart_dirty_price() = runTest(testDispatcher) {
        // Given
        val itemsCount = 1
        val price = 12.3

        val items = listOf(CartData.cartItem.copy(price = 2 * price, quantityIncrementCount = 2))
        val snapshotItems = items.map { item ->
            SnapshotItem(
                productId = item.product.idProduit,
                itemId = item.product.itemId ?: "",
                privateData = item.product.privateData ?: "",
                acceptSubstitution = item.acceptsSubstitution,
                quantity = 1,
                price = price,
                comment = ""
            )
        }

        given(shoppingCartRepository.getTotalItems()).willReturn(itemsCount)

        val snapshot: CartSnapshot = mock()
        given(snapshot.price).willReturn(price)
        given(snapshot.syncedItems).willReturn(snapshotItems)
        given(shoppingCartRepository.snapshot).willReturn(snapshot)

        given(shoppingCartRepository.getAll(CartType.ALL)).willReturn(items)

        storeStatusSubject.onNext(StorePresent(storeFixtureLegacy.copy(eCommerceServices = listOf(mock()))))

        // When
        val res = useCase.cartsState.first()

        // Then
        assertEquals(CartsState.FilledCart(balance = 2 * price, itemsCount = itemsCount), res)
    }
}
