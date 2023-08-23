package com.intermarche.moninter.domain.cart

import android.content.SharedPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
class CartsSyncerUseCaseTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @get:Rule
    val coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Mock
    private lateinit var userStoreManager: UserStoresManager

    @Mock private lateinit var onlinePreferences: OnlinePreferences

    @Mock private lateinit var cartRepository: SyncingCartRepository

    @Mock lateinit var sharedPreferences: SharedPreferences

    lateinit var expectedStoreId: String
    var expectedRcId: String? = null
    var expectedAnonymousCartId: String? = null
    var expectedValuationNeeded: Boolean = false
    lateinit var expectedEvents: List<CartEvent>
    var expectedCartSnapshot: CartSnapshot? = null

    var synchronizeCatsCheckArgs = false
    val synchronizeCartsResponses =
        mutableListOf<CompletableDeferred<Result<SynchronizedItems.FilledSynchronizedItems>>>()

    var synchronizeCartsCalls = 0

    private val serverCartsRepository: ServerCartsRepository = object :
        ServerCartsRepository {
        override suspend fun getCarts(
            storeId: String,
            rcId: String?,
            anonymousCartId: String?,
            cartSnapshot: CartSnapshot?,
        ): Result<SynchronizedItems.FilledSynchronizedItems> = Result.failure(NotImplementedError())

        override suspend fun synchronizeCarts(
            storeId: String,
            rcId: String?,
            anonymousCartId: String?,
            valuationNeeded: Boolean,
            events: List<CartEvent>,
            cartSnapshot: CartSnapshot?,
        ): Result<SynchronizedItems.FilledSynchronizedItems> {
            if (synchronizeCatsCheckArgs) {
                assertEquals(expectedStoreId, storeId)
                assertEquals(expectedRcId, rcId)
                assertEquals(expectedAnonymousCartId, anonymousCartId)
                assertEquals(expectedValuationNeeded, valuationNeeded)
                assertEquals(expectedEvents, events)
                assertEquals(expectedCartSnapshot, cartSnapshot)
            }

            synchronizeCartsCalls++
            return synchronizeCartsResponses[synchronizeCartsCalls - 1].await()
        }

        override suspend fun merge(
            storeId: String,
            rcId: String,
            anonymousCartId: String,
            keepAuthenticatedCarts: Boolean,
        ): Result<SynchronizedItems.FilledSynchronizedItems> = Result.failure(NotImplementedError())

        override suspend fun deleteCarts(
            rcId: String,
            sellerId: String?,
        ): Result<Unit> = Result.failure(NotImplementedError())

        override suspend fun deleteAnonymousCarts(
            anonymousCartId: String,
            sellerId: String?,
        ): Result<Unit> = Result.failure(NotImplementedError())
    }

    @Mock private lateinit var cartsSyncerJobsRepository: CartsSyncerJobsRepository

    private val appScope: TestScope = TestScope()

    @Mock private lateinit var syncer: ShoppingCartSyncer

    lateinit var useCase: CartsSyncerUseCase

    @Before
    fun setUp() {
        FeatureFlippingLocal.init(sharedPreferences)

        given(sharedPreferences.getBoolean(eq(FeatureFlippingConfig.getAnonymousCartId()), any())).willReturn(true)

        expectedStoreId = "storeId"
        expectedRcId = "accountId"
        expectedAnonymousCartId = null
        expectedValuationNeeded = false
        expectedEvents = emptyList()
        expectedCartSnapshot = null

        synchronizeCartsResponses.add(CompletableDeferred())

        useCase = CartsSyncerUseCase(
            userStoreManager = userStoreManager,
            onlinePreferences = onlinePreferences,
            cartRepository = cartRepository,
            serverCartsRepository = serverCartsRepository,
            cartsSyncerJobsRepository = cartsSyncerJobsRepository,
            appScope = appScope,
            syncer = syncer,
            backgroundDispatcher = testDispatcher,
            exceptionReporter = mock(),
        )
    }

    private suspend fun givenOkSynchronizeCarts() {
        given(onlinePreferences.getAuthProfile())
            .willReturn(com.intermarche.moninter.domain.account.Data.authProfile)
        given(cartRepository.anonymousCartId).willReturn("anonymousCartId")

        given(userStoreManager.getStoreOrError())
            .willReturn(Single.just(com.intermarche.moninter.domain.store.Data.store))

        given(cartRepository.getCartsEvents()).willReturn(emptyList())
        given(cartRepository.getCartsSnapshot()).willReturn(Data.cartSnapshot)
    }

    @Test
    fun should_run_sync_when_queue_empty() = appScope.runTest {
        // Given
        givenOkSynchronizeCarts()

        // When
        val res = launch { useCase.runSync(valuationNeeded = false) }

        runCurrent()

        assertEquals(1, synchronizeCartsCalls)
        synchronizeCartsResponses[0].complete(Result.success(Data.filledSynchronizedItems))

        runCurrent()

        // Then
        assertTrue(res.isCompleted)
    }

    @Test
    fun should_cancel_previous_when_already_running() = appScope.runTest {
        // Given
        givenOkSynchronizeCarts()

        synchronizeCartsResponses.add(0, CompletableDeferred())
        synchronizeCartsResponses.add(1, CompletableDeferred())

        // When
        val res1 = launch { useCase.runSync(valuationNeeded = false) }
        runCurrent()
        assertEquals(1, synchronizeCartsCalls)

        val res2 = launch { useCase.runSync(valuationNeeded = false) }
        runCurrent()

        // Then
        assertEquals(2, synchronizeCartsCalls)

        synchronizeCartsResponses[0].complete(Result.success(Data.filledSynchronizedItems))

        runCurrent()

        assertFalse(res1.isCompleted)
        assertFalse(res2.isCompleted)

        synchronizeCartsResponses[1].complete(Result.success(Data.filledSynchronizedItems))

        runCurrent()
        assertTrue(res1.isCompleted)
        assertTrue(res2.isCompleted)
    }

    @Test
    fun should_ask_valuations() = appScope.runTest {
        // Given
        givenOkSynchronizeCarts()

        synchronizeCatsCheckArgs = true
        expectedValuationNeeded = true

        // When
        val res = launch { useCase.runSync(valuationNeeded = true) }

        runCurrent()

        assertEquals(1, synchronizeCartsCalls)
        synchronizeCartsResponses[0].complete(Result.success(Data.filledSynchronizedItems))

        runCurrent()

        // Then
        assertTrue(res.isCompleted)
    }

    @Test
    fun should_keep_valuation_flag_after_cancel() = appScope.runTest {
        // Given
        givenOkSynchronizeCarts()

        synchronizeCartsResponses.add(0, CompletableDeferred())
        synchronizeCartsResponses.add(1, CompletableDeferred())

        synchronizeCatsCheckArgs = true
        expectedValuationNeeded = true

        // When
        val res1 = launch { useCase.runSync(valuationNeeded = true) }
        runCurrent()
        assertEquals(1, synchronizeCartsCalls)

        expectedValuationNeeded = true
        expectedCartSnapshot = Data.cartSnapshot

        val res2 = launch { useCase.runSync(valuationNeeded = false) }
        runCurrent()

        // Then
        assertEquals(2, synchronizeCartsCalls)

        synchronizeCartsResponses[0].complete(Result.success(Data.filledSynchronizedItems))

        runCurrent()

        assertFalse(res1.isCompleted)
        assertFalse(res2.isCompleted)

        synchronizeCartsResponses[1].complete(Result.success(Data.filledSynchronizedItems))

        runCurrent()
        assertTrue(res1.isCompleted)
        assertTrue(res2.isCompleted)
    }

    @Test
    fun should_not_send_cart_snapshot_on_first_connected_sync() = appScope.runTest {
        // Given
        givenOkSynchronizeCarts()

        synchronizeCatsCheckArgs = true
        expectedCartSnapshot = null

        // When
        val res = launch { useCase.runSync(valuationNeeded = false) }

        runCurrent()

        assertEquals(1, synchronizeCartsCalls)
        synchronizeCartsResponses[0].complete(Result.success(Data.filledSynchronizedItems))

        runCurrent()

        // Then
        assertTrue(res.isCompleted)
    }

    @Test
    fun should_not_send_cart_snapshot_anonymous_syncs() = appScope.runTest {
        // Given
        givenOkSynchronizeCarts()
        expectedRcId = null
        expectedAnonymousCartId = "anonymousCartId"
        given(onlinePreferences.getAuthProfile()).willReturn(null)

        synchronizeCartsResponses.add(0, CompletableDeferred())
        synchronizeCartsResponses.add(1, CompletableDeferred())

        synchronizeCatsCheckArgs = true
        expectedCartSnapshot = Data.cartSnapshot

        // When
        val res1 = launch { useCase.runSync(valuationNeeded = false) }
        runCurrent()
        assertEquals(1, synchronizeCartsCalls)
        synchronizeCartsResponses[0].complete(Result.success(Data.filledSynchronizedItems))
        runCurrent()

        assertTrue(res1.isCompleted)

        val res2 = launch { useCase.runSync(valuationNeeded = false) }
        runCurrent()

        // Then
        assertEquals(2, synchronizeCartsCalls)

        synchronizeCartsResponses[1].complete(Result.success(Data.filledSynchronizedItems))

        runCurrent()
        assertTrue(res2.isCompleted)
    }

    @Test
    fun should_send_cart_snapshot_after_first_connected_sync() = appScope.runTest {
        // Given
        givenOkSynchronizeCarts()

        synchronizeCartsResponses.add(0, CompletableDeferred())
        synchronizeCartsResponses.add(1, CompletableDeferred())

        synchronizeCatsCheckArgs = true
        expectedCartSnapshot = null

        // When
        val res1 = launch { useCase.runSync(valuationNeeded = false) }
        runCurrent()
        assertEquals(1, synchronizeCartsCalls)
        synchronizeCartsResponses[0].complete(Result.success(Data.filledSynchronizedItems))
        runCurrent()

        assertTrue(res1.isCompleted)

        expectedCartSnapshot = Data.cartSnapshot
        val res2 = launch { useCase.runSync(valuationNeeded = false) }
        runCurrent()

        // Then
        assertEquals(2, synchronizeCartsCalls)
        synchronizeCartsResponses[1].complete(Result.success(Data.filledSynchronizedItems))

        runCurrent()
        assertTrue(res2.isCompleted)
    }

    @Test
    fun should_clean_anonymousCartId_on_404() = appScope.runTest {
        // Given
        givenOkSynchronizeCarts()
        synchronizeCartsResponses.add(1, CompletableDeferred())

        // When
        val res = launch { useCase.runSync(valuationNeeded = false) }

        synchronizeCartsResponses[0].complete(
            Result.failure(
                UnknownCartIdException(
                    ServiceNotFoundException(null, null, Throwable()),
                ),
            ),
        )
        runCurrent()

        synchronizeCartsResponses[1].complete(Result.success(Data.filledSynchronizedItems))

        runCurrent()

        // Then
        assertTrue(res.isCompleted)

        verify(cartRepository).clearCartsSnapshot()
    }
}
