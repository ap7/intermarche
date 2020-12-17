package com.intermarche.moninter.data.network.checkout

import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.network.store.delivery.StoreDeliveryJson

import com.intermarche.moninter.data.utils.MockServer
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.mock
import io.reactivex.observers.TestObserver
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.RecordedRequest
import okio.Buffer
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class CheckoutApiTest {

    @Rule @JvmField val mockServer = MockServer()

    private lateinit var data: Data
    private lateinit var httpApiFactory: HttpApiFactory
    private lateinit var api: CheckoutApi

    @Before
    fun before() {
        FeatureFlippingLocal.init(mock())
        data = Data()
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        api = httpApiFactory.createHttpAPi()
    }

    @After
    fun after() {
        httpApiFactory.clearCache()
    }

    @Test
    fun should_parse_checkout_response() {
        // Given
        mockServer.setDispatcher { request -> dispatchCheckout(request, "checkout_methods_response.json") }
        val observer = TestObserver<StoreDeliveryJson>()
        // When
        api.getDeliveryMethods(mock())
                .subscribe(observer)
        // Then
        observer.assertValueCount(1)
        observer.assertValue { response -> response == data.json.responseCheckout }
        observer.assertComplete()
    }


    private fun dispatchCheckout(request: RecordedRequest, fileName: String) = when {
        request.path.startsWith("/tunnelachat/v1/tunnelAchat/etape1RecuperationCreneaux") -> {
            CheckoutApiTest::class.java.classLoader?.getResourceAsStream(fileName).use { stream ->
                MockResponse().setResponseCode(200).setBody(Buffer().readFrom(stream))
            }
        }
        else -> MockResponse().setResponseCode(404)
    }
}
