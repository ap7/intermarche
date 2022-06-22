package com.intermarche.moninter.data.network.store

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.network.TestResourceMockResponseParse.createMockResponseFromTestResource
import com.intermarche.moninter.data.network.account.AccountApi
import com.intermarche.moninter.data.utils.MockServer
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UnauthorizedException
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.LatLonBounds
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.junit.MockitoJUnitRunner

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class NetworkStoreRepositoryTest {

    @get:Rule
    val coroutinesTestRule = CoroutinesTestRule()

    private val data = Data()
    private lateinit var mockServer: MockServer
    private lateinit var httpApiFactory: HttpApiFactory
    private lateinit var networkStoreRepository: NetworkStoreRepository
    private val detailsCache = mock<Cache<Store>>()
    private val nextSlotsCache = mock<Cache<List<NextTimeSlot>>>()

    private val storeApi = mock<StoreApi>()
    private val accountApi = mock<AccountApi>()
    private val onlinePreferences = mock<OnlinePreferences>()
    private lateinit var repository: NetworkStoreRepository
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun before() {
        mockServer = MockServer().apply { start() }
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        networkStoreRepository = NetworkStoreRepository(
            storeApi = httpApiFactory.createHttpAPi(),
            accountApi = accountApi,
            storeDetailsCache = detailsCache,
            nextSlotsCache = nextSlotsCache,
            onlinePreferences = onlinePreferences,
            itmInterceptor = mock(),
            backgroundDispatcher = testDispatcher
        )
        repository = NetworkStoreRepository(
            storeApi = storeApi,
            accountApi = accountApi,
            storeDetailsCache = detailsCache,
            nextSlotsCache = nextSlotsCache,
            onlinePreferences = onlinePreferences,
            itmInterceptor = mock(),
            backgroundDispatcher = testDispatcher
        )
    }

    @Test
    fun should_not_throw_exception_when_receiving_null_body() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(204)
        }
        val observer = TestObserver<StoreRepository.StoresSearchResult>()
        networkStoreRepository.searchStores(
            StoreRepository.Query(
                LatLon(2.23, 45.54), 20,
                LatLonBounds.create(LatLon(2.23, 45.54), 1000)
            )
        ).subscribe(observer)
        observer.assertNoErrors()
    }

    @Test
    fun should_complete_when_request_successful() {
        mockServer.setDispatcher {
            createMockResponseFromTestResource("storesearch.json")
        }
        val observer = TestObserver<StoreRepository.StoresSearchResult>()
        networkStoreRepository.searchStores(
            StoreRepository.Query(
                LatLon(2.23, 45.54), 20,
                LatLonBounds.create(LatLon(2.23, 45.54), 1000)
            )
        ).subscribe(observer)
        observer.assertNoErrors()
    }

    @Test
    fun should_get_store_detail_successfully() {
        mockServer.setDispatcher {
            createMockResponseFromTestResource("storedetail.json")
        }
        val observer = TestObserver<Store>()
        networkStoreRepository.getStoreDetails("06583").subscribe(observer)
        observer.assertNoErrors()
        verify(detailsCache).put(eq("06583"), any(), any())
    }

    @After
    fun after() {
        httpApiFactory.clearCache()
        mockServer.stop()
    }

    @Test
    fun should_check_password_fail_when_server_failure() {
        // Given
        given(storeApi.checkPassword(eq("id"), eq("pwd"))).willReturn(
            Completable.error(
                RuntimeException("Test error")
            )
        )

        // When
        val test = repository.checkPassword("id", "pwd").test()

        // Then
        test.assertError { it is RuntimeException }
    }

    @Test
    fun should_check_password_succeed_when_server_OK() {
        // Given
        given(storeApi.checkPassword(eq("id"), eq("pwd"))).willReturn(Completable.complete())

        // When
        val test = repository.checkPassword("id", "pwd").test()

        // Then
        test.assertNoErrors()
            .assertValueCount(1)
            .assertValueAt(0) { it }
    }

    @Test
    fun should_check_password_return_false_when_server_has_401() {
        // Given
        given(storeApi.checkPassword(eq("id"), eq("pwd"))).willReturn(
            Completable.error(
                UnauthorizedException("", RuntimeException())
            )
        )

        // When
        val test = repository.checkPassword("id", "pwd").test()

        // Then
        test.assertNoErrors()
            .assertValueCount(1)
            .assertValueAt(0) { !it }
    }

    @Test
    fun should_get_cache_for_details_when_it_is_present() {
        // Given

        given(detailsCache.get("storeId")).willReturn(data.domain.store)

        // When
        val test = repository.getStoreDetails("storeId").test()

        // Then
        test.assertValueCount(1)
            .assertValueAt(0) { it === data.domain.store }

        verifyNoInteractions(storeApi)
    }

    @Test
    fun should_not_get_cache_for_details_when_forceLoad_is_true() {
        // Given

        given(storeApi.storeDetails(eq("storeId"))).willReturn(Single.just(data.json.storeJson))

        // When
        val test = repository.getStoreDetails("storeId", forceLoad = true).test()

        // Then
        test.assertValueCount(1)
            .assertValueAt(0) { it == data.domain.store }

        verify(detailsCache, never()).get(any())
        verify(detailsCache).put(eq("storeId"), eq(data.domain.store), any())
    }

    @Test
    fun should_get_cache_when_getting_nextSlots_and_cache_has_it() = runTest(testDispatcher) {
        // Given
        given(nextSlotsCache.get("storeId")).willReturn(listOf(data.domain.nextSlot))
        // When
        launch {
            val res = networkStoreRepository.getNextTimeSlot("storeId")
            assertEquals(res.getOrNull(), listOf(data.domain.nextSlot))
        }
        // Then
    }

    @Test
    fun should_put_into_cache_when_storeApi_had_a_result() = runTest(testDispatcher) {
        // Given
        given(storeApi.storeNextTimeSlots(eq("storeId"))).willReturn(
            listOf(data.json.nextSlotJson)
        )
        given(nextSlotsCache.get(any())).willReturn(null)

        // When
        val res = repository.getNextTimeSlot("storeId")

        // The
        assertEquals(1, res.getOrNull()?.size)

        verify(nextSlotsCache).put(eq("storeId"), any(), any())
    }

    @Test
    fun should_not_read_from_cache_when_forceLoad_is_specified() = runTest(testDispatcher) {
        // Given
        given(storeApi.storeNextTimeSlots(eq("storeId"))).willReturn(
            listOf(data.json.nextSlotJson)
        )

        // When
        val res = repository.getNextTimeSlot("storeId", forceLoad = true)

        // Then
        assertEquals(1, res.getOrNull()?.size)

        verify(nextSlotsCache, never()).get(any())
        verify(nextSlotsCache).put(eq("storeId"), any(), any())
    }

    /* *****************************************************
     *  get delivered pdv by CP/city
     * *****************************************************/

    @Test
    fun should_get_list_of_pdv_that_deliver_CP_when_called() {
        // Given
        val zipcode = "ZipCode"
        val city = "myCity"
        val sigmaStore = SigmaStoreDetailJson(1234, "storeId")
        given(
            storeApi.getStoresShippingInCity(
                eq(city),
                eq(zipcode)
            )
        ).willReturn(Single.just(listOf(sigmaStore)))

        // When
        val test = repository.getStoresIdDelivered(city, zipcode).test()

        // Then
        test.assertNoErrors()
            .assertValueCount(1)
            .assertValueAt(0) {
                it.isNotEmpty() && it[0] == "storeId"
            }
    }

    @Test
    fun should_return_empty_list_when_ws_error() {
        // Given
        val zipcode = "ZipCode"
        val city = "myCity"
        given(storeApi.getStoresShippingInCity(eq(city), eq(zipcode))).willReturn(
            Single.error(
                Throwable()
            )
        )

        // When
        val test = repository.getStoresIdDelivered(city, zipcode).test()

        // Then
        test.assertNoErrors()
            .assertValueCount(1)
            .assertValueAt(0) {
                it.isEmpty()
            }
    }

    /* *****************************************************
     * get store history
     * *****************************************************/

    @Test
    fun should_get_used_store_history() {
        // Given
        val storeJson = data.json.storeJson
        val store = data.domain.store
        given(accountApi.getUserFavoriteStores(any())).willReturn(Single.just(listOf(storeJson)))
        given(onlinePreferences.getAuthProfile()).willReturn(authProfile)
        // When
        val test = repository.getStoresHistoryForUser().test()

        // Then
        test.assertNoErrors()
            .assertValueCount(1)
            .assertValueAt(0) {
                it.size == 1 &&
                    it[0] == store
            }
    }

    @Test
    fun should_return_illegal_exception_when_no_account() {
        // Given
        given(onlinePreferences.getAuthProfile()).willReturn(null)
        // When
        val test = repository.getStoresHistoryForUser().test()

        // Then
        test.assertError { it is IllegalStateException }
    }

    private val authProfile = AuthProfile("accessToken", "accountId")
}
