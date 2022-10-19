package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.eq
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class ShoppingCartsUseCaseTest {
    @get:Rule
    val coroutinesTestRule = CoroutinesTestRule()

    @Mock
    private lateinit var shoppingCartRepository: ShoppingCartRepository
    @Mock
    private lateinit var onlinePreferences: OnlinePreferences
    @Mock
    private lateinit var serverCartsRepository: ServerCartsRepository
    @Mock
    private lateinit var cartsSyncerJobsRepository: CartsSyncerJobsRepository

    lateinit var useCase: ShoppingCartsUseCase

    @Before
    fun setup() {
        useCase = ShoppingCartsUseCase(
            shoppingCartRepository, onlinePreferences, serverCartsRepository, cartsSyncerJobsRepository
        )

        given(shoppingCartRepository.getAllCartItems()).willReturn(
            mutableMapOf(
                SynchronizedItems.CartSeller(ITM_SELLER_ID, null, null) to listOf(Data.cartItem, Data.cartItem),
                SynchronizedItems.CartSeller("SellerID", null, null) to listOf(Data.cartItem)
            )
        )
    }

    @Test
    fun should_return_items_deleted() = runTest {
        // Given
        given(onlinePreferences.containsAccount()).willReturn(false)
        given(shoppingCartRepository.isAnonymousCartEnabled).willReturn(true)
        given(shoppingCartRepository.serverCartId).willReturn("anonymousCartId")
        // When
        val res = useCase.clearSellerCart("SellerID")

        // Then
        assertEquals(listOf(Data.cartItem), res.getOrNull())
    }

    @Test
    fun should_call_delete_anonymous_when_not_connected() = runTest {
        // Given
        given(onlinePreferences.containsAccount()).willReturn(false)
        given(shoppingCartRepository.isAnonymousCartEnabled).willReturn(true)
        given(shoppingCartRepository.serverCartId).willReturn("anonymousCartId")
        // When
        useCase.clearSellerCart("SellerID")

        // Then
        verify(serverCartsRepository).deleteAnonymousCarts(eq("anonymousCartId"), eq("SellerID"))
    }

    @Test
    fun should_call_delete_anonymous_when_connected() = runTest {
// Given
        given(onlinePreferences.containsAccount()).willReturn(true)
        given(onlinePreferences.getAuthProfile())
            .willReturn(com.intermarche.moninter.domain.account.Data.authProfile)

        // When
        useCase.clearSellerCart("SellerID")

        // Then
        verify(serverCartsRepository).deleteCarts(eq("accountId"), eq("SellerID"))
    }

    @Test
    fun should_clear_local_snapshot_after_successfull_delete() = runTest {
        // Given
        given(onlinePreferences.containsAccount()).willReturn(false)
        given(shoppingCartRepository.isAnonymousCartEnabled).willReturn(true)
        given(shoppingCartRepository.serverCartId).willReturn(null)

        // When
        useCase.clearSellerCart("SellerID")

        // Then
        verify(shoppingCartRepository).clearSellerCart(eq("SellerID"))
        verify(cartsSyncerJobsRepository).runSync()
    }
}
