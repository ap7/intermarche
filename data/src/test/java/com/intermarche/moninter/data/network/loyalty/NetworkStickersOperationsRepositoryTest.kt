@file:Suppress("MaximumLineLength")

package com.intermarche.moninter.data.network.loyalty

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.utils.MockServer
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.stickers.StickersOperation
import com.intermarche.moninter.domain.stickers.StickersOperation.Status.EARN
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import io.reactivex.observers.TestObserver
import okhttp3.mockwebserver.MockResponse
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class NetworkStickersOperationsRepositoryTest {

    @Rule
    @JvmField
    val mockServer = MockServer()

    private lateinit var loyaltyApi: LoyaltyApi
    private lateinit var httpApiFactory: HttpApiFactory

    @Mock
    lateinit var cache: Cache<List<StickersOperation>>

    lateinit var repository: NetworkStickersOperationsRepository

    @Before
    fun setup() {
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        loyaltyApi = HttpApiFactory(mockServer.baseUrl).createHttpAPi()

        repository = NetworkStickersOperationsRepository(loyaltyApi, cache)
    }

    @After
    fun after() {
        httpApiFactory.clearCache()
    }

    @Test
    @Suppress("MaxLineLength")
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
                    }""",
            )
        }

        given(cache.get(any())).willReturn(null)

        // When
        val observer = TestObserver<List<StickersOperation>>()
        repository.getOperations().subscribe(observer)

        // Then
        observer.assertValue(stickersOperations)
        observer.assertComplete()
        observer.assertNoErrors()
    }

    @Test
    @Suppress("MaxLineLength")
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
                    }""",
            )
        }

        given(cache.get(any())).willReturn(null)

        // When
        val res = repository.getOperations().test()

        // Then
        res.assertError { it is Exception }
    }

    @Test
    fun should_use_cache() {
        // Given
        given(cache.get(eq("STICKERS_OPERATIONS"))).willReturn(stickersOperations)

        // When
        val res = repository.getOperations().test()

        // Then
        res.assertValue(stickersOperations)
        res.assertComplete()
        res.assertNoErrors()
    }

    @Test
    @Suppress("MaxLineLength")
    fun should_send_valid_share_request() {
        // Given
        val code = "OP1"
        val senderCardNumber = "1234567890123456789"
        val recipientCardNumber = "9876543210987654321"
        val stickersQty = 3
        val recipientOpIn = true

        mockServer.setDispatcher { MockResponse().setResponseCode(204) }

        // When
        val res = repository.shareStickers(
            code,
            senderCardNumber,
            recipientCardNumber,
            stickersQty,
            recipientOpIn,
        )
            .test()

        // Then
        val request = mockServer.takeRequest()

        assertEquals(
            """{"header":{"loyaltyCode":"IF","language":"FR","channel":"WEB"},"body":{"senderCardNumber":"1234567890123456789","recipientCardNumber":"9876543210987654321","stickersQty":3,"recipientOptIn":true}}""",
            request.body.readUtf8(),
        )
        res.assertComplete()
    }

    @Test
    @Suppress("MaxLineLength")
    fun should_parse_share_errors() {
        // Given
        val code = "OP1"
        val senderCardNumber = "1234567890123456789"
        val recipientCardNumber = "9876543210987654321"
        val stickersQty = 3
        val recipientOpIn = true

        mockServer.setDispatcher {
            MockResponse().setResponseCode(400).setBody(
                """{
                        "errors": [
                        {
                            "code": "RECIPIENT_CARD_INVALID",
                            "message": "Not valid request, the {{parameter=<string>}} with {{value=<string>}} is not supported"
                        }
                        ]
                    }""",
            )
        }

        // When
        val res = repository.shareStickers(
            code,
            senderCardNumber,
            recipientCardNumber,
            stickersQty,
            recipientOpIn,
        )
            .test()

        // Then
        res.assertError(BadRequestException::class.java)
        res.assertError { (it as BadRequestException).code == "RECIPIENT_CARD_INVALID" }
    }

    @Suppress("MaxLineLength")
    private val stickersOperations = listOf(
        StickersOperation(
            code = "PYR",
            startDate = "01/01/2021",
            earnEndDate = "31/03/2021",
            burnEndDate = "01/04/2021",
            status = EARN,
            type = StickersOperation.Type.DIGITAL,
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
            bookingUrl = null,
        ),
    )
}
