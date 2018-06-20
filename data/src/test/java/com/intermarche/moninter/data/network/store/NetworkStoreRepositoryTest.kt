package com.intermarche.moninter.data.network.store

import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.network.UnauthorizedException
import com.intermarche.moninter.data.utils.MockServer
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.LatLonBounds
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository.Query
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
import io.reactivex.observers.TestObserver
import okhttp3.mockwebserver.MockResponse
import okio.Buffer
import org.junit.After
import org.junit.Before
import org.junit.Test

class NetworkStoreRepositoryTest {
    private lateinit var mockServer: MockServer
    private lateinit var httpApiFactory: HttpApiFactory
    private lateinit var networkStoreRepository: NetworkStoreRepository

    @Before()
    fun before() {
        mockServer = MockServer().apply { start() }
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        networkStoreRepository = NetworkStoreRepository(httpApiFactory.createHttpAPi())
    }

    @Test
    fun should_not_throw_exception_when_receiving_null_body() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(204)
        }
        val observer = TestObserver<List<Store>>()
        networkStoreRepository.searchStores(Query(LatLon(2.23, 45.54), 20,
                                                  LatLonBounds.create(LatLon(2.23, 45.54), 1000))).subscribe(observer)
        observer.assertNoErrors()
    }

    @Test
    fun should_complete_when_request_successful() {
        mockServer.setDispatcher {
            NetworkStoreRepositoryTest::class.java.classLoader.getResourceAsStream("storesearch.json").use { stream ->
                MockResponse().setResponseCode(200).setBody(Buffer().readFrom(stream))
            }
        }
        val observer = TestObserver<List<Store>>()
        networkStoreRepository.searchStores(Query(LatLon(2.23, 45.54), 20,
                                                  LatLonBounds.create(LatLon(2.23, 45.54), 1000))).subscribe(observer)
        observer.assertNoErrors()
    }

    @Test
    fun should_get_store_detail_successfully() {
        mockServer.setDispatcher {
            NetworkStoreRepositoryTest::class.java.classLoader.getResourceAsStream("storedetail.json").use { stream ->
                MockResponse().setResponseCode(200).setBody(Buffer().readFrom(stream))
            }
        }
        val observer = TestObserver<Store>()
        networkStoreRepository.getStoreDetails("06583").subscribe(observer)
        observer.assertNoErrors()
    }

    @After
    fun after() {
        httpApiFactory.clearCache()
        mockServer.stop()
    }

    @Test
    fun should_check_password_fail_when_server_failure() {
        // Given
        val storeApi = mock<StoreApi>()
        val repository = NetworkStoreRepository(storeApi)
        given(storeApi.checkPassword(eq("id"), eq("pwd"))).willReturn(Completable.error(RuntimeException("Test error")))

        // When
        val test = repository.checkPassword("id", "pwd").test()

        // Then
        test.assertError { it is RuntimeException }

    }

    @Test
    fun should_check_password_succeed_when_server_OK() {
        // Given
        val storeApi = mock<StoreApi>()
        val repository = NetworkStoreRepository(storeApi)
        given(storeApi.checkPassword(eq("id"), eq("pwd"))).willReturn(Completable.complete())

        // When
        val test = repository.checkPassword("id", "pwd").test()

        // Then
        test.assertNoErrors()
                .assertValueCount(1)
                .assertValueAt(0) { it == true }

    }

    @Test
    fun should_check_password_return_false_when_server_has_401() {
        // Given
        val storeApi = mock<StoreApi>()
        val repository = NetworkStoreRepository(storeApi)
        given(storeApi.checkPassword(eq("id"), eq("pwd"))).willReturn(Completable.error(UnauthorizedException("", RuntimeException())))

        // When
        val test = repository.checkPassword("id", "pwd").test()

        // Then
        test.assertNoErrors()
                .assertValueCount(1)
                .assertValueAt(0) { it == false }

    }
}