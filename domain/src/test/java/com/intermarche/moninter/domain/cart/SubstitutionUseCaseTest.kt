package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.product.Data
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import kotlinx.coroutines.test.runBlockingTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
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

@RunWith(MockitoJUnitRunner::class)
class SubstitutionUseCaseTest {
    @Mock
    lateinit var shoppingCartRepository: ShoppingCartRepository

    @Mock
    lateinit var syncer: ShoppingCartSyncer

    lateinit var useCase: SubstitutionUseCase

    @Before
    fun setup() {
        useCase = SubstitutionUseCase(shoppingCartRepository, syncer)
    }

    @Test
    fun should_not_do_useless_update_cart_flag() = runBlockingTest {
        // Given
        given(shoppingCartRepository.snapshot).willReturn(null)

        // When
        useCase.updateSubstitutionStatuses(true, emptyMap())

        // Then
        verify(shoppingCartRepository, times(0))
            .updateCartSubstitution(anyBoolean(), any())
        verify(shoppingCartRepository, times(0))
            .updateSubstitution(any(), anyBoolean(), any())
        verify(syncer).notifyChange()
    }

    @Test
    fun should_sync_after_cart_flag() = runBlockingTest {
        // Given
        given(shoppingCartRepository.snapshot).willReturn(null)

        val product = Data().puProduct
        val product1 = product.copy(idProduit = "1")

        var updated = false

        Mockito.`when`(
            shoppingCartRepository.updateCartSubstitution(
                anyBoolean(),
                any()
            )
        ).thenAnswer {
            assertFalse(it.getArgument<Boolean>(0))
            it.getArgument<()->Unit>(1).invoke()
            mock(ShoppingCart.Item::class.java)
        }

        given(syncer.forceSyncNowBlocking(false))
            .willReturn(Single.just(SynchronizedItems.Empty))

        Mockito.`when`(
            shoppingCartRepository.updateSubstitution(
                any(),
                anyBoolean(),
                any()
            )
        ).thenAnswer {
            when (it.getArgument<Product>(0)) {
                product1 -> assertTrue(it.getArgument<Boolean>(1))
                else -> assertTrue(false)
            }
            updated = true
            it.getArgument<()->Unit>(2).invoke()
            mock(ShoppingCart.Item::class.java)
        }

        // When
        useCase.updateSubstitutionStatuses(false, mapOf(product1 to true))

        // Then
        verify(syncer).notifyChange()
        assertTrue(updated)
    }

    @Test
    fun should_update_items_flag() = runBlockingTest {
        // Given
        given(shoppingCartRepository.snapshot).willReturn(null)

        val product = Data().puProduct
        val product1 = product.copy(idProduit = "1")
        val product2 = product.copy(idProduit = "2")
        val product3 = product.copy(idProduit = "3")

        var updated = false

        val items = mapOf(
            product1 to true,
            product2 to false,
            product3 to false,
        )

        Mockito.`when`(
            shoppingCartRepository.updateSubstitution(
                any(),
                ArgumentMatchers.anyBoolean(),
                any()
            )
        ).thenAnswer {
            when (it.getArgument<Product>(0)) {
                product1 -> assertTrue(it.getArgument<Boolean>(1))
                product2 -> assertFalse(it.getArgument<Boolean>(1))
                product3 -> assertFalse(it.getArgument<Boolean>(1))
                else -> assertTrue(false)
            }
            updated = true
            it.getArgument<()->Unit>(2).invoke()
            mock(ShoppingCart.Item::class.java)
        }

        // When
        useCase.updateSubstitutionStatuses(true, items)

        // Then
        verify(syncer).notifyChange()
        assertTrue(updated)
    }
}
