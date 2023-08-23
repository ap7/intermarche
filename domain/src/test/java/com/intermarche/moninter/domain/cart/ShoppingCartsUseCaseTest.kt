package com.intermarche.moninter.domain.cart

import android.content.SharedPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import io.reactivex.Observable
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
    private val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()

    @get:Rule
    val coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Mock
    private lateinit var shoppingCartRepository: ShoppingCartRepository

    @Mock
    private lateinit var onlinePreferences: OnlinePreferences

    @Mock
    private lateinit var serverCartsRepository: ServerCartsRepository

    @Mock
    private lateinit var cartsSyncerJobsRepository: CartsSyncerJobsRepository

    @Mock
    private lateinit var productCategoryRepository: ProductCategoryRepository

    @Mock
    private lateinit var sharedPreferences: SharedPreferences

    lateinit var useCase: ShoppingCartsUseCase

    @Before
    fun setup() {
        FeatureFlippingLocal.init(sharedPreferences)

        useCase = ShoppingCartsUseCase(
            shoppingCartRepository, cartsSyncerJobsRepository, onlinePreferences,
            serverCartsRepository, productCategoryRepository, testDispatcher,
        )

        given(shoppingCartRepository.getAllCartItems()).willReturn(
            mutableMapOf(
                SynchronizedItems.CartSeller(ITM_SELLER_ID, null, null) to listOf(Data.cartItem, Data.cartItem),
                SynchronizedItems.CartSeller("SellerID", null, null) to listOf(Data.cartItem),
            ),
        )
    }

    @Test
    fun should_return_items_deleted() = runTest {
        // Given
        given(onlinePreferences.containsAccount()).willReturn(false)
        given(shoppingCartRepository.isAnonymousCartEnabled).willReturn(true)
        given(shoppingCartRepository.anonymousCartId).willReturn("anonymousCartId")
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
        given(shoppingCartRepository.anonymousCartId).willReturn("anonymousCartId")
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
        given(shoppingCartRepository.anonymousCartId).willReturn(null)

        // When
        useCase.clearSellerCart("SellerID")

        // Then
        verify(shoppingCartRepository).clearSellerCart(eq("SellerID"))
    }

    @Test
    fun should_sync_carts_with_valuations() = runTest(testDispatcher) {
        // Given
        given(cartsSyncerJobsRepository.runSync(eq(true))).willReturn(Result.failure(Exception()))

        // When
        val res = useCase.syncCarts()

        // Then
        assertTrue(res.isFailure)
    }

    @Test
    fun should_fetch_universe_on_synccarts() = runTest(testDispatcher) {
        // Given
        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getAnonymousCartId()), any()))
            .willReturn(true)

        given(cartsSyncerJobsRepository.runSync(eq(true)))
            .willReturn(Result.success(Data.filledSynchronizedItems))
        given(productCategoryRepository.observeUniverses()).willReturn(Observable.just(emptyList()))

        // When
        val res = useCase.syncCarts()

        // Then
        assertTrue(res.isSuccess)
    }

    @Test
    fun should_synchronize_carts_when_remaining_events() = runTest(testDispatcher) {
        // Given
        given(shoppingCartRepository.getCartsEvents()).willReturn(listOf(Data.cartEvent))

        // When
        useCase.synchronizeCartBeforeCheckout()

        // Then
        verify(cartsSyncerJobsRepository).runSync()
    }
}
