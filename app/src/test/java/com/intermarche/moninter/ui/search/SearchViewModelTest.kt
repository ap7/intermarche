package com.intermarche.moninter.ui.search

import com.intermarche.moninter.data.ProductRepository
import com.intermarche.moninter.network.NetworkInfo
import com.intermarche.moninter.network.NetworkInfoService
import io.reactivex.observers.TestObserver
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class SearchViewModelTest {

    @Mock lateinit var networkInfoService: NetworkInfoService
    @Mock lateinit var productRepository: ProductRepository

    @Test
    fun should_emit_network_not_available_when_not_connected() {
        testNetworkInfoService(false)
    }

    @Test
    fun should_emit_network_available_when_connected() {
        testNetworkInfoService(true)
    }

    private fun testNetworkInfoService(isConnected: Boolean) {
        given(networkInfoService.getNetworkInfo()).willReturn(NetworkInfo(isConnected))
        val searchViewModel = SearchViewModel(networkInfoService, productRepository)

        val testObserver = TestObserver<NetworkInfo>()
        searchViewModel.observeNetworkInfo().subscribe(testObserver)

        testObserver.assertValue(NetworkInfo(isConnected))
        testObserver.assertComplete()
    }
}