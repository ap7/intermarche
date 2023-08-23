package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.eq
import io.reactivex.subjects.PublishSubject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class MapProductsToCartQuantityDelegateTest {
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    @Mock
    lateinit var shoppingCartRepository: ShoppingCartRepository

    lateinit var delegate: MapProductsToCartQuantityDelegate

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        delegate = MapProductsToCartQuantityDelegate(shoppingCartRepository)
    }

    private val items = listOf(Data.cartItem)

    private val products = items.map { it.product } + Data.cartItem.product.copy(itemId = "45678")

    @Test
    fun should_enrich_with_quantity() = runTest {
        // Given
        given(shoppingCartRepository.changes).willReturn(PublishSubject.create())
        given(shoppingCartRepository.get(eq("12345"), any())).willReturn(items[0])
        given(shoppingCartRepository.get(eq("45678"), any())).willReturn(null)

        // When
        val res = delegate.toItems(products).first()

        // Then
        assertEquals(products, res.map { it.product })
        assertEquals(2, res[0].quantityIncrementCount)
        assertEquals(0, res[1].quantityIncrementCount)
    }

    @Test
    fun should_react_carts_changes() = runTest {
        // Given
        val changes = PublishSubject.create<Optional<SynchronizedItems>>()
        given(shoppingCartRepository.changes).willReturn(changes)

        given(shoppingCartRepository.get(eq("12345"), any())).willReturn(items[0])
        given(shoppingCartRepository.get(eq("45678"), any())).willReturn(null)

        val values = mutableListOf<List<ShoppingCart.Item>>()

        // When
        val collectJob = launch(UnconfinedTestDispatcher()) {
            delegate.toItems(products).toList(values)
        }

        given(shoppingCartRepository.get(eq("12345"), any())).willReturn(
            items[0].copy(quantityIncrementCount = 3),
        )
        changes.onNext(empty())

        // Then
        collectJob.cancel()

        assertEquals(2, values.count())
        val res = values.last()
        assertEquals(products, res.map { it.product })
        assertEquals(3, res[0].quantityIncrementCount)
        assertEquals(0, res[1].quantityIncrementCount)
    }

    @Test
    fun should_not_emit_when_no_changes_on_list() = runTest {
        // Given
        val changes = PublishSubject.create<Optional<SynchronizedItems>>()
        given(shoppingCartRepository.changes).willReturn(changes)

        given(shoppingCartRepository.get(eq("12345"), any())).willReturn(items[0])
        given(shoppingCartRepository.get(eq("45678"), any())).willReturn(null)

        val values = mutableListOf<List<ShoppingCart.Item>>()

        // When
        val collectJob = launch(UnconfinedTestDispatcher()) {
            delegate.toItems(products).toList(values)
        }
        changes.onNext(empty())

        // Then
        collectJob.cancel()

        assertEquals(1, values.size)
    }
}
