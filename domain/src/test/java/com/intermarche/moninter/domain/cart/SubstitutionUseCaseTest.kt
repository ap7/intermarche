package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.mock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers
import org.mockito.ArgumentMatchers.anyBoolean
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import com.intermarche.moninter.domain.product.Data as ProductData

@RunWith(MockitoJUnitRunner::class)
@OptIn(ExperimentalCoroutinesApi::class)
class SubstitutionUseCaseTest {
    @Mock
    lateinit var shoppingCartRepository: ShoppingCartRepository

    @Mock
    lateinit var syncer: CartsSyncerJobsRepository

    lateinit var useCase: SubstitutionUseCase

    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    @Before
    fun setup() {
        useCase = SubstitutionUseCase(shoppingCartRepository, syncer)
    }

    @Test
    fun should_not_do_useless_update_cart_flag() = runTest {
        // Given
        given(shoppingCartRepository.cartSubstitution).willReturn(true)
        given(syncer.runSync()).willReturn(Result.success(Data.filledSynchronizedItems))

        // When
        useCase.updateSubstitutionStatuses(true, emptyMap())

        // Then
        verify(shoppingCartRepository, times(0))
            .updateCartSubstitution(anyBoolean(), any())
        verify(shoppingCartRepository, times(0))
            .updateSubstitution(any(), anyBoolean(), any())
    }

    @Test
    fun should_update_items_flags_after_cart_flag_change() = runTest {
        // Given
        given(shoppingCartRepository.cartSubstitution).willReturn(false)
        given(syncer.runSync()).willReturn(Result.success(Data.filledSynchronizedItems))

        val product = ProductData().puProduct
        val product1 = product.copy(itemId = "1")
        val product2 = product.copy(itemId = "2")
        val product3 = product.copy(itemId = "3")

        var updated = false

        val items = mapOf(
            product1 to true,
            product2 to false,
            product3 to false,
        )

        Mockito.`when`(
            shoppingCartRepository.updateCartSubstitution(
                ArgumentMatchers.anyBoolean(),
                any(),
            ),
        ).thenAnswer {
            assertTrue(it.getArgument<Boolean>(0))
            it.getArgument<() -> Unit>(1).invoke()
        }

        Mockito.`when`(
            shoppingCartRepository.updateSubstitution(
                any(),
                ArgumentMatchers.anyBoolean(),
                any(),
            ),
        ).thenAnswer {
            when (it.getArgument<Product>(0)) {
                product2 -> assertFalse(it.getArgument<Boolean>(1))
                product3 -> assertFalse(it.getArgument<Boolean>(1))
                else -> assertTrue(false)
            }
            updated = true
            it.getArgument<() -> Unit>(2).invoke()
            mock(ShoppingCart.Item::class.java)
        }

        // When
        useCase.updateSubstitutionStatuses(true, items)

        // Then
        assertTrue(updated)
    }

    @Test
    fun should_update_items_flag_from_cart() = runTest {
        // Given
        given(shoppingCartRepository.cartSubstitution).willReturn(true)
        given(syncer.runSync()).willReturn(Result.success(Data.filledSynchronizedItems))

        val product = ProductData().puProduct
        val product1 = product.copy(itemId = "1")
        val product2 = product.copy(itemId = "2")
        val product3 = product.copy(itemId = "3")

        var updated = false

        val items = mapOf(
            product1 to true,
            product2 to false,
            product3 to false,
        )

        given(shoppingCartRepository.get(product1.itemId!!)).willReturn(
            product1.toItem(acceptsSubstitution = false),
        )

        given(shoppingCartRepository.get(product2.itemId!!)).willReturn(
            product2.toItem(acceptsSubstitution = false),
        )

        given(shoppingCartRepository.get(product3.itemId!!)).willReturn(
            product3.toItem(acceptsSubstitution = true),
        )

        Mockito.`when`(
            shoppingCartRepository.updateSubstitution(
                any(),
                ArgumentMatchers.anyBoolean(),
                any(),
            ),
        ).thenAnswer {
            when (it.getArgument<Product>(0)) {
                product1 -> assertTrue(it.getArgument<Boolean>(1))
                product3 -> assertFalse(it.getArgument<Boolean>(1))
                else -> assertTrue(false)
            }
            updated = true
            it.getArgument<() -> Unit>(2).invoke()
            mock(ShoppingCart.Item::class.java)
        }

        // When
        useCase.updateSubstitutionStatuses(true, items)

        // Then
        assertTrue(updated)
    }
}
