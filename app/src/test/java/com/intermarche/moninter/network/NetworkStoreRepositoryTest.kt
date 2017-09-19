package com.intermarche.moninter.network

import com.intermarche.moninter.data.store.LatLon
import com.intermarche.moninter.data.store.LatLonBounds
import com.intermarche.moninter.data.store.NetworkStoreRepository
import com.intermarche.moninter.data.store.Store
import com.intermarche.moninter.data.store.StoreRepository.Query
import com.intermarche.moninter.utils.MockServer
import io.reactivex.observers.TestObserver
import okhttp3.mockwebserver.MockResponse
import org.junit.After
import org.junit.Before
import org.junit.Test

/**
 * Created by MNGUYEN on 18/09/2017.
 */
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


    @After
    fun after() {
        httpApiFactory.clearCache()
        mockServer.stop()
    }

}