package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UnauthorizedException
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import io.reactivex.Single
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class MergeCartsOnAuthUseCaseTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @get:Rule
    val coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Mock
    private lateinit var shoppingCartRepository: ShoppingCartRepository
    @Mock
    private lateinit var serverCartsRepository: ServerCartsRepository
    @Mock
    private lateinit var userStoresManager: UserStoresManager
    @Mock
    private lateinit var onlinePreferences: OnlinePreferences
    @Mock
    private lateinit var cartsSyncerJobsRepository: CartsSyncerJobsRepository

    private lateinit var useCase: MergeCartsOnAuthUseCase

    private lateinit var authProfile: AuthProfile
    private lateinit var store: Store

    @Before
    fun setup() {
        useCase = MergeCartsOnAuthUseCase(
            shoppingCartRepository = shoppingCartRepository,
            serverCartsRepository = serverCartsRepository,
            userStoreManager = userStoresManager,
            onlinePreferences = onlinePreferences,
            cartsSyncerJobsRepository = cartsSyncerJobsRepository
        )
    }

    private fun givenGetConnectedCartsRequirements() {
        authProfile = com.intermarche.moninter.domain.account.Data.authProfile
        store = com.intermarche.moninter.domain.store.Data.store
        given(onlinePreferences.getAuthProfile())
            .willReturn(authProfile)
        given(userStoresManager.getStoreOrError())
            .willReturn(Single.just(store))
    }

    @Test
    fun should_not_ask_merge_when_no_anonymous_carts() = runTest {
        // Given
        given(shoppingCartRepository.serverCartId).willReturn(null)

        givenGetConnectedCartsRequirements()

        // When
        val res = useCase.shouldAskForMergeChoice()

        // Then
        assertNull(res)
    }

    @Test
    fun should_take_connected_carts_when_no_anonymous_carts() = runTest {
        // Given
        given(shoppingCartRepository.serverCartId).willReturn(null)
        givenGetConnectedCartsRequirements()
        given(serverCartsRepository.getCarts(store.id, authProfile.accountId, null))
            .willReturn(Result.success(Data.filledSynchronizedItems))

        // When
        useCase.shouldAskForMergeChoice()

        // Then
        verify(serverCartsRepository, never()).deleteAnonymousCarts(any(), any())
        verify(serverCartsRepository).getCarts(any(), any(), any())
        verify(shoppingCartRepository).updateCartsSnapshot(
            eq(emptyList()),
            eq(Data.filledSynchronizedItems),
            eq(Data.filledSynchronizedItems.cartId)
        )
    }

    @Test
    fun should_not_ask_merge_when_anonymous_carts_empty() = runTest {
        // Given
        given(shoppingCartRepository.serverCartId).willReturn("anonymousCartId")
        val snapshot: CartSnapshot = mock()
        given(snapshot.price).willReturn(0.0)
        given(shoppingCartRepository.snapshot).willReturn(snapshot)

        givenGetConnectedCartsRequirements()
        given(
            serverCartsRepository.merge(
                storeId = eq(store.id),
                rcId = eq(authProfile.accountId),
                anonymousCartId = eq("anonymousCartId"),
                keepAuthenticatedCarts = eq(true)
            )
        ).willReturn(Result.success(Data.filledSynchronizedItems))

        // When
        val res = useCase.shouldAskForMergeChoice()

        // Then

        assertNull(res)
    }

    @Test
    fun should_take_connected_carts_when_anonymous_carts_empty() = runTest {
        // Given
        given(shoppingCartRepository.serverCartId).willReturn("anonymousCartId")
        val snapshot: CartSnapshot = mock()
        given(snapshot.price).willReturn(0.0)
        given(shoppingCartRepository.snapshot).willReturn(snapshot)

        givenGetConnectedCartsRequirements()
        given(
            serverCartsRepository.merge(
                storeId = eq(store.id),
                rcId = eq(authProfile.accountId),
                anonymousCartId = eq("anonymousCartId"),
                keepAuthenticatedCarts = eq(true)
            )
        ).willReturn(Result.success(Data.filledSynchronizedItems))

        // When
        useCase.shouldAskForMergeChoice()

        // Then
        verify(shoppingCartRepository).updateCartsSnapshot(
            eq(emptyList()),
            eq(Data.filledSynchronizedItems),
            eq(Data.filledSynchronizedItems.cartId)
        )
    }

    @Test
    fun should_not_ask_merge_when_connected_carts_empty() = runTest {
        // Given
        val connectedCarts = Data.filledSynchronizedItems.copy(amount = 0.0)

        given(shoppingCartRepository.serverCartId).willReturn("anonymousCartId")
        val snapshot: CartSnapshot = mock()
        given(snapshot.price).willReturn(10.0)
        given(shoppingCartRepository.snapshot).willReturn(snapshot)

        givenGetConnectedCartsRequirements()

        given(serverCartsRepository.getCarts(store.id, authProfile.accountId, null))
            .willReturn(Result.success(connectedCarts))

        given(
            serverCartsRepository.merge(
                storeId = eq(store.id),
                rcId = eq(authProfile.accountId),
                anonymousCartId = eq("anonymousCartId"),
                keepAuthenticatedCarts = eq(true)
            )
        ).willReturn(Result.success(Data.filledSynchronizedItems))

        // When
        val res = useCase.shouldAskForMergeChoice()

        // Then

        assertNull(res)
    }

    @Test
    fun should_ask_merge_when_carts_not_empty() = runTest {
        // Given
        val connectedCarts = Data.filledSynchronizedItems.copy(amount = 20.0, itemsCount = 5)

        given(shoppingCartRepository.serverCartId).willReturn("anonymousCartId")
        val snapshot: CartSnapshot = mock()
        given(snapshot.price).willReturn(10.0)
        given(shoppingCartRepository.getTotalItems()).willReturn(3)
        given(shoppingCartRepository.snapshot).willReturn(snapshot)

        givenGetConnectedCartsRequirements()

        given(serverCartsRepository.getCarts(store.id, authProfile.accountId, null))
            .willReturn(Result.success(connectedCarts))

        // When
        val res = useCase.shouldAskForMergeChoice()

        // Then

        assertNotNull(res)
        res?.apply {
            assertEquals(10.0, anonymousCartsAmount, 0.001)
            assertEquals(3, anonymousCartsItemsCount)
            assertEquals(20.0, connectedCartsAmount, 0.001)
            assertEquals(5, connectedCartsItemsCount)
        }
    }

    @Test
    fun should_keep_connected_cart_on_errors() = runTest {
        // Given
        given(shoppingCartRepository.serverCartId).willReturn("anonymousCartId")
        val snapshot: CartSnapshot = mock()
        given(snapshot.price).willReturn(10.0)
        given(shoppingCartRepository.snapshot).willReturn(snapshot)

        givenGetConnectedCartsRequirements()

        given(serverCartsRepository.getCarts(store.id, authProfile.accountId, null))
            .willReturn(Result.failure(UnauthorizedException(null, Exception(), "")))

        // When
        val res = useCase.shouldAskForMergeChoice()

        // Then
        assertNull(res)
    }

    @Test
    fun should_merge_update_snapshot() = runTest {
        // Given
        given(shoppingCartRepository.serverCartId).willReturn("anonymousCartId")

        givenGetConnectedCartsRequirements()

        given(
            serverCartsRepository.merge(
                storeId = eq(store.id),
                rcId = eq(authProfile.accountId),
                anonymousCartId = eq("anonymousCartId"),
                keepAuthenticatedCarts = eq(true)
            )
        ).willReturn(Result.success(Data.filledSynchronizedItems))

        // When
        useCase.keepAllCarts()

        // Then
        verify(shoppingCartRepository).updateCartsSnapshot(
            eq(emptyList()),
            eq(Data.filledSynchronizedItems),
            eq(Data.filledSynchronizedItems.cartId)
        )
    }

    @Test
    fun should_send_continue_with_anonymous_carts() = runTest {
        // Given
        given(shoppingCartRepository.serverCartId).willReturn("anonymousCartId")

        givenGetConnectedCartsRequirements()

        // When
        useCase.continueWithAnonymousCart()

        // Then
        verify(serverCartsRepository).merge(
            storeId = eq(store.id),
            rcId = eq(authProfile.accountId),
            anonymousCartId = eq("anonymousCartId"),
            keepAuthenticatedCarts = eq(false)
        )
    }

    @Test
    fun should_send_merge_carts() = runTest {
        // Given
        given(shoppingCartRepository.serverCartId).willReturn("anonymousCartId")

        givenGetConnectedCartsRequirements()

        // When
        useCase.keepAllCarts()

        // Then
        verify(serverCartsRepository).merge(
            storeId = eq(store.id),
            rcId = eq(authProfile.accountId),
            anonymousCartId = eq("anonymousCartId"),
            keepAuthenticatedCarts = eq(true)
        )
    }

    @Test
    fun should_delete_anonymous_carts() = runTest {
        // Given
        given(shoppingCartRepository.serverCartId).willReturn("anonymousCartId")

        givenGetConnectedCartsRequirements()

        // When
        useCase.continueWithConnectedCart()

        // Then
        verify(serverCartsRepository).deleteAnonymousCarts(eq("anonymousCartId"), any())
    }

    @Test
    fun should_continue_with_connected_update_snapshot() = runTest {
        // Given
        givenGetConnectedCartsRequirements()

        given(
            serverCartsRepository.getCarts(
                storeId = eq(store.id),
                rcId = eq(authProfile.accountId),
                anonymousCartId = any()
            )
        ).willReturn(Result.success(Data.filledSynchronizedItems))

        // When
        useCase.continueWithConnectedCart()

        // Then
        verify(shoppingCartRepository).updateCartsSnapshot(
            eq(emptyList()),
            eq(Data.filledSynchronizedItems),
            eq(Data.filledSynchronizedItems.cartId)
        )
    }
}
