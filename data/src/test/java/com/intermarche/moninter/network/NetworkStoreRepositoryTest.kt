package com.intermarche.moninter.network

import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.LatLonBounds
import com.intermarche.moninter.data.network.store.NetworkStoreRepository
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository.Query
import com.intermarche.moninter.utils.MockServer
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
}