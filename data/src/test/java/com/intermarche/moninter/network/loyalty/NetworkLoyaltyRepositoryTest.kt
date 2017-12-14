package com.intermarche.moninter.network.loyalty

import com.google.gson.Gson
import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.network.account.AccountService
import com.intermarche.moninter.data.network.loyalty.LoyaltyApi
import com.intermarche.moninter.data.network.loyalty.NetworkLoyaltyRepository
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.utils.MockServer
import io.reactivex.observers.TestObserver
import okhttp3.mockwebserver.MockResponse
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

@RunWith(MockitoJUnitRunner::class)
class NetworkLoyaltyRepositoryTest {

    @Rule @JvmField val mockServer = MockServer()

    private lateinit var loyaltyApi: LoyaltyApi
    private lateinit var httpApiFactory: HttpApiFactory

    @Mock lateinit var onlinePreferences: OnlinePreferences
    @Mock lateinit var accountService: AccountService

    @Before
    fun before() {
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        loyaltyApi = HttpApiFactory(mockServer.baseUrl).createHttpAPi()
    }

    @After
    fun after() {
        httpApiFactory.clearCache()
    }

    @Test
    fun should_parse_body() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(200).setBody(
                    """{
                            "num" : "1234567890123456789",
                            "nbVisitesEnCours" : "2",
                            "tauxBonusEnCours" : "2500",
                            "bonusEnCours" : "420",
                            "bonusObtenuPrecedent" : "0",
                            "tauxBonusPrecedent" : "3200",
                            "solde" : "374",
                            "numPdv" : "12345",
                            "dateHeure" : "2017-01-01T11:59:59+01:00",
                            "soldeRaz" : "825",
                            "nbVisitesPourBonus" : "4",
                            "statut" : "OPE",
                            "flagRAZ": "false",
                            "nbVisitesPrecedent" : "3"
                    }"""
            )
        }


        val loyaltyRepository = NetworkLoyaltyRepository(loyaltyApi, Gson(), accountService, onlinePreferences)

        val observer = TestObserver<LoyaltyState>()
        loyaltyRepository.getLoyaltyInfos("", "", "", ZonedDateTime.now()).subscribe(observer)

        observer.assertValue(LoyaltyState(
                status = LoyaltyState.Status.OK,
                infos = LoyaltyState.Infos(loyaltyNumber = "1234567890123456789",
                                           storeId = "12345",
                                           visitsInProgress = 2,
                                           minVisitsForBonus = 4,
                                           dateTime = ZonedDateTime.parse("2017-01-01T11:59:59+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                           currentBonusRate = 2500,
                                           currentBonus = 420,
                                           balance = 374)
        ))
        observer.assertComplete()
        observer.assertNoErrors()
    }

    @Test
    fun should_parse_canceled_error_body() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(400).setBody(
                    """{
                        "fidErrors": [
                            {
                             "code" : "3",
                             "msg" : "Carte Résiliée"
                            }
                        ]
                    }"""
            )
        }

        val loyaltyApi = HttpApiFactory(mockServer.baseUrl).createHttpAPi<LoyaltyApi>()
        val loyaltyRepository = NetworkLoyaltyRepository(loyaltyApi, Gson(), accountService, onlinePreferences)

        val observer = TestObserver<LoyaltyState>()
        loyaltyRepository.getLoyaltyInfos("", "", "", ZonedDateTime.now()).subscribe(observer)
        observer.assertError { error -> error is LoyaltyException && error.type == LoyaltyException.Type.CANCELED }
    }

    @Test
    fun should_parse_bad_matching_error_body() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(400).setBody(
                    """{
                        "fidErrors": [
                            {
                             "code" : "4",
                             "msg" : "Le nom/prénom (ou date de naissance si renseignée) ne correspond pas au porteur de la carte"
                            }
                        ]
                    }"""
            )
        }

        val loyaltyApi = HttpApiFactory(mockServer.baseUrl).createHttpAPi<LoyaltyApi>()
        val loyaltyRepository = NetworkLoyaltyRepository(loyaltyApi, Gson(), accountService, onlinePreferences)

        val observer = TestObserver<LoyaltyState>()
        loyaltyRepository.getLoyaltyInfos("", "", "", ZonedDateTime.now()).subscribe(observer)
        observer.assertError { error -> error is LoyaltyException && error.type == LoyaltyException.Type.BAD_MATCHING }
    }

}