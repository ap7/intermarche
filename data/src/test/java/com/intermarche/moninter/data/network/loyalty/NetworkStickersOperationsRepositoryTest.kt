package com.intermarche.moninter.data.network.loyalty

import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.utils.MockServer
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.stickers.StickersOperation
import com.intermarche.moninter.domain.stickers.StickersOperation.Status.EARN
import io.reactivex.observers.TestObserver
import okhttp3.mockwebserver.MockResponse
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class NetworkStickersOperationsRepositoryTest {

    @Rule @JvmField val mockServer = MockServer()

    private lateinit var loyaltyApi: LoyaltyApi
    private lateinit var httpApiFactory: HttpApiFactory

    lateinit var repository: NetworkStickersOperationsRepository

    @Before
    fun setup() {
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        loyaltyApi = HttpApiFactory(mockServer.baseUrl).createHttpAPi()

        repository = NetworkStickersOperationsRepository(loyaltyApi)
    }

    @After
    fun after() {
        httpApiFactory.clearCache()
    }

    @Test
    fun should_parse_operations() {
        // Given
        mockServer.setDispatcher {
            MockResponse().setResponseCode(200).setBody(
                    """{
                        "operations": [{
                        "code": "PYR",
                        "startDate": "01/01/2021",
                        "earnEndDate": "31/03/2021",
                        "burnEndDate": "01/04/2021",
                        "status": "EARN",
                        "earnCountDown": 43,
                        "burnCountDown": 44,
                        "title": "Pour faire de bons plats, collectionnez de bons plats.",
                        "color": "#ef1033",
                        "description": null,
                        "associatedStoreId": "4382",
                        "shortName": "PYREX",
                        "logo": "https://images.ctfassets.net/26cqtpvnd0cd/SdqZ1GWMwOYINEux0ugmh/445ac1490d36a014a2b3b260719ce971/pyrexx80.png",
                        "links": [{
                            "type": "modality",
                            "url": "https://pyrex.intermarche.com/#ancre_modalite"
                            }, {
                            "type": "landing",
                            "url": "https://pyrex.intermarche.com"
                            }]
                        }]
                    }""")
        }

        // When
        val observer = TestObserver<List<StickersOperation>>()
        repository.getOperations().subscribe(observer)

        // Then
        observer.assertValue(listOf(
                StickersOperation(
                        code = "PYR",
                        startDate = "01/01/2021",
                        earnEndDate = "31/03/2021",
                        burnEndDate = "01/04/2021",
                        status = EARN,
                        earnCountDown = 43,
                        burnCountDown = 44,
                        title = "Pour faire de bons plats, collectionnez de bons plats.",
                        color = "#ef1033",
                        description = null,
                        associatedStoreId = "4382",
                        shortName = "PYREX",
                        logoUrl = "https://images.ctfassets.net/26cqtpvnd0cd/SdqZ1GWMwOYINEux0ugmh/445ac1490d36a014a2b3b260719ce971/pyrexx80.png",
                        modalityUrl = "https://pyrex.intermarche.com/#ancre_modalite",
                        landingUrl = "https://pyrex.intermarche.com",
                        bookingUrl = null)))
        observer.assertComplete()
        observer.assertNoErrors()
    }

    @Test
    fun should_reject_incomplete_operations() {
        // Given
        mockServer.setDispatcher {
            MockResponse().setResponseCode(200).setBody(
                    """{
                        "operations": [{
                        "code": null,
                        "startDate": "null,
                        "earnEndDate": null,
                        "burnEndDate": "01/04/2021",
                        "status": "EARN",
                        "earnCountDown": 43,
                        "burnCountDown": 44,
                        "title": "Pour faire de bons plats, collectionnez de bons plats.",
                        "color": "#ef1033",
                        "description": null,
                        "associatedStoreId": "4382",
                        "shortName": "PYREX",
                        "logo": "https://images.ctfassets.net/26cqtpvnd0cd/SdqZ1GWMwOYINEux0ugmh/445ac1490d36a014a2b3b260719ce971/pyrexx80.png",
                        "links": [{
                            "type": "modality",
                            "url": "https://pyrex.intermarche.com/#ancre_modalite"
                            }, {
                            "type": "landing",
                            "url": "https://pyrex.intermarche.com"
                        }]
                    }""")
        }

        // When
        val res = repository.getOperations().test()

        // Then
        res.assertError { it is Exception }
    }
}