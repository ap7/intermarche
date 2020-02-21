package com.intermarche.moninter.data.network.loyalty

import com.google.gson.Gson
import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.network.ServiceUnavailableException
import com.intermarche.moninter.data.utils.MockServer
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.OK
import com.intermarche.moninter.domain.loyalty.Quadruplet
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import okhttp3.mockwebserver.MockResponse
import org.hamcrest.CoreMatchers.equalTo
import org.hamcrest.CoreMatchers.notNullValue
import org.hamcrest.CoreMatchers.nullValue
import org.hamcrest.MatcherAssert.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import retrofit2.Response

@RunWith(MockitoJUnitRunner::class)
class NetworkLoyaltyRepositoryTest {

    @Rule @JvmField val mockServer = MockServer()

    private lateinit var loyaltyApi: LoyaltyApi
    private lateinit var httpApiFactory: HttpApiFactory

    @Mock lateinit var accountService: AccountService
    @Mock lateinit var cache: Cache<LoyaltyState>
    @Mock lateinit var localPreferences: LocalPreferences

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
    fun should_parse_get_loyalty_infos_body() {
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

        val loyaltyRepository = NetworkLoyaltyRepository(loyaltyApi, Gson(), accountService, cache, false, localPreferences)

        val observer = TestObserver<LoyaltyState>()
        loyaltyRepository.getLoyaltyInfos("", "", "", ZonedDateTime.now()).subscribe(observer)

        observer.assertValue(LoyaltyState(
                status = LoyaltyState.Status.OK,
                infos = LoyaltyState.Infos(loyaltyNumber = "1234567890123456789",
                                           visitsInProgress = 2,
                                           minVisitsForBonus = 4,
                                           balance = 374,
                                           storeId = "12345",
                                           dateTime = ZonedDateTime.parse("2017-01-01T11:59:59+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                           operational = true)
        ))
        observer.assertComplete()
        observer.assertNoErrors()
    }

    @Test
    fun should_parse_get_loyalty_infos_canceled_error_body() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(400).setBody(
                    """{
                         "code" : "3",
                         "msg" : "Carte Résiliée"
                    }"""
            )
        }

        val loyaltyApi = HttpApiFactory(mockServer.baseUrl).createHttpAPi<LoyaltyApi>()
        val loyaltyRepository = NetworkLoyaltyRepository(loyaltyApi, Gson(), accountService, cache, false, localPreferences)

        val observer = TestObserver<LoyaltyState>()
        loyaltyRepository.getLoyaltyInfos("", "", "", ZonedDateTime.now()).subscribe(observer)
        observer.assertError { error -> error == LoyaltyException(LoyaltyException.Type.CANCELED) }
    }

    @Test
    fun should_parse_get_loyalty_infos_service_unavailable() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(503).setBody("")
        }

        val loyaltyApi = HttpApiFactory(mockServer.baseUrl).createHttpAPi<LoyaltyApi>()
        val loyaltyRepository = NetworkLoyaltyRepository(loyaltyApi, Gson(), accountService, cache, false, localPreferences)

        val observer = TestObserver<LoyaltyState>()
        loyaltyRepository.getLoyaltyInfos("", "", "", ZonedDateTime.now()).subscribe(observer)
        observer.assertError { error -> error is ServiceUnavailableException }
    }

    @Test
    fun should_parse_get_loyalty_infos_bad_matching_error_body() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(400).setBody(
                    """{
                         "code" : "4",
                         "msg" : "Le nom/prénom (ou date de naissance si renseignée) ne correspond pas au porteur de la carte"
                    }"""
            )
        }

        val loyaltyApi = HttpApiFactory(mockServer.baseUrl).createHttpAPi<LoyaltyApi>()
        val loyaltyRepository = NetworkLoyaltyRepository(loyaltyApi, Gson(), accountService, cache, false, localPreferences)

        val observer = TestObserver<LoyaltyState>()
        loyaltyRepository.getLoyaltyInfos("", "", "", ZonedDateTime.now()).subscribe(observer)
        observer.assertError { error -> error == LoyaltyException(LoyaltyException.Type.BAD_MATCHING) }
    }

    @Test
    fun should_parse_get_loyalty_infos_bad_card_number_error_body() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(400).setBody(
                    """{
                         "code" : "1",
                         "msg" : "Algorithme incorrect"
                    }"""
            )
        }

        val loyaltyApi = HttpApiFactory(mockServer.baseUrl).createHttpAPi<LoyaltyApi>()
        val loyaltyRepository = NetworkLoyaltyRepository(loyaltyApi, Gson(), accountService, cache, false, localPreferences)

        val observer = TestObserver<LoyaltyState>()
        loyaltyRepository.getLoyaltyInfos("", "", "", ZonedDateTime.now()).subscribe(observer)
        observer.assertError { error -> error == LoyaltyException(LoyaltyException.Type.UNKNOWN_CARD) }
    }

    @Test
    fun should_transform_obtain_balanceReset_when_reset_fields_are_provided_for_get_loyalty_infos() {
        /* GIVEN */
        val loyaltyApi: LoyaltyApi = mock()
        val gson: Gson = mock()
        val accountService: AccountService = mock()

        val repository = NetworkLoyaltyRepository(
                loyaltyApi = loyaltyApi,
                gson = gson,
                accountService = accountService,
                cache = cache,
                isFeatureLsCardEnabled = false,
                localPreferences = localPreferences)
        val response = LoyaltyResponseJson(
                loyaltyNumber = "loyaltyNumber",
                visitsInProgress = 1,
                minVisitsForBonus = 1,
                currentBonusRate = 1,
                currentBonus = 1,
                balance = 1,
                storeId = "storeId",
                dateTime = "2018-01-05T13:18:00+01:00",
                isResetPeriod = true,
                resetBalance = 125,
                resetBalanceMeasuredDate = "2018-01-05",
                resetEndDate = "2018-01-07",
                bonusSentence = "Bravo !",
                cardStatus = null
        )
        given(loyaltyApi.getLoyaltyInfos(any(), any())).willReturn(Single.just(Response.success(response)))

        /* WHEN */
        val loyaltyInfos = repository.getLoyaltyInfos("number", "firstname", "lastname").blockingGet()

        /* THEN */
        assertThat(loyaltyInfos.infos, notNullValue())
        val info = loyaltyInfos.infos!!
        assertThat(info, notNullValue())
        assertThat(info.balanceReset, notNullValue())
        assertThat(info.balanceReset!!.amount, equalTo(125))
        assertThat(info.balanceReset!!.lastUpdateDate, equalTo(LocalDate.of(2018, 1, 5)))
        assertThat(info.balanceReset!!.endDate, equalTo(LocalDate.of(2018, 1, 7)))

    }

    @Test
    fun should_transform_get_null_balanceReset_when_reset_parameter_is_missing() {
        /* GIVEN */
        val loyaltyApi: LoyaltyApi = mock()
        val gson: Gson = mock()
        val accountService: AccountService = mock()

        val repository = NetworkLoyaltyRepository(
                loyaltyApi = loyaltyApi,
                gson = gson,
                accountService = accountService,
                cache = cache,
                isFeatureLsCardEnabled = false,
                localPreferences = localPreferences
        )
        val response = LoyaltyResponseJson(
                loyaltyNumber = "loyaltyNumber",
                visitsInProgress = 1,
                minVisitsForBonus = 1,
                currentBonusRate = 1,
                currentBonus = 1,
                bonusSentence = "Bravo !",
                balance = 1,
                storeId = "storeId",
                dateTime = "2018-01-05T13:18:00+01:00",
                isResetPeriod = true,// vvv Won't help as below params are empty vvv
                resetBalance = null,
                resetBalanceMeasuredDate = null,
                resetEndDate = null,
                cardStatus = null

        )
        given(loyaltyApi.getLoyaltyInfos(any(), any())).willReturn(Single.just(Response.success(response)))

        /* WHEN */
        val loyaltyInfos = repository.getLoyaltyInfos("number", "firstname", "lastname").blockingGet()

        /* THEN */
        assertThat(loyaltyInfos.infos, notNullValue())
        val info = loyaltyInfos.infos!!
        assertThat(info, notNullValue())
        assertThat(info.balanceReset, nullValue())
    }

    @Test
    fun should_transform_get_null_balanceReset_when_all_parameters_are_present_but_flag_is_false() {
        /* GIVEN */
        val loyaltyApi: LoyaltyApi = mock()
        val gson: Gson = mock()
        val accountService: AccountService = mock()

        val repository = NetworkLoyaltyRepository(
                loyaltyApi = loyaltyApi,
                gson = gson,
                accountService = accountService,
                cache = cache,
                isFeatureLsCardEnabled = false,
                localPreferences = localPreferences)
        val response = LoyaltyResponseJson(
                loyaltyNumber = "loyaltyNumber",
                visitsInProgress = 1,
                minVisitsForBonus = 1,
                currentBonusRate = 1,
                currentBonus = 1,
                balance = 1,
                storeId = "storeId",
                dateTime = "2018-01-05T13:18:00+01:00",
                resetBalance = 120,
                isResetPeriod = false,
                resetBalanceMeasuredDate = "05/01/2018",
                resetEndDate = "13/01/2018",
                bonusSentence = "Bravo !",
                cardStatus = null

        )
        given(loyaltyApi.getLoyaltyInfos(any(), any())).willReturn(Single.just(Response.success(response)))

        /* WHEN */
        val loyaltyInfos = repository.getLoyaltyInfos("number", "firstname", "lastname").blockingGet()

        /* THEN */
        assertThat(loyaltyInfos.infos, notNullValue())
        val info = loyaltyInfos.infos!!
        assertThat(info, notNullValue())
        assertThat(info.balanceReset, nullValue())
    }

    @Test
    fun should_not_crash_when_reset_date_formats_are_not_as_expected_in_specs() {
        /* GIVEN */
        val loyaltyApi: LoyaltyApi = mock()
        val gson: Gson = mock()
        val accountService: AccountService = mock()

        val repository = NetworkLoyaltyRepository(
                loyaltyApi = loyaltyApi,
                gson = gson,
                accountService = accountService,
                cache = cache,
                isFeatureLsCardEnabled = false,
                localPreferences = localPreferences)
        val response = LoyaltyResponseJson(
                loyaltyNumber = "loyaltyNumber",
                visitsInProgress = 1,
                minVisitsForBonus = 1,
                currentBonusRate = 1,
                currentBonus = 1,
                balance = 1,
                storeId = "storeId",
                dateTime = "2018-01-05T13:18:00+01:00",
                isResetPeriod = true,
                resetBalance = 125,
                resetBalanceMeasuredDate = "05/01/2018",// Unexpected format
                resetEndDate = "05/01/2018",// Unexpected format
                bonusSentence = "Bravo !",
                cardStatus = null
        )
        given(loyaltyApi.getLoyaltyInfos(any(), any())).willReturn(Single.just(Response.success(response)))

        /* WHEN */
        val loyaltyInfos = repository.getLoyaltyInfos("number", "firstname", "lastname").blockingGet()

        /* THEN */
        assertThat(loyaltyInfos.infos, notNullValue())
        val info = loyaltyInfos.infos!!
        assertThat(info, notNullValue())
        assertThat(info.balanceReset, nullValue())
    }

    @Test
    fun should_delete_loyalty_card() {
        // Given
        val account: Account = mock()
        given(accountService.updateAccount(any(), any())).willReturn(Completable.complete())
        val loyaltyRepository = NetworkLoyaltyRepository(loyaltyApi, Gson(), accountService, cache, false, localPreferences)
        // When
        loyaltyRepository.deleteLoyaltyCard("", "", "", "").test()
        // Then
        then(accountService).should(once()).updateAccount(any(), any())
    }


    @Test
    fun should_parse_verify_loyalty_card_body() {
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


        val loyaltyRepository = NetworkLoyaltyRepository(loyaltyApi, Gson(), accountService, cache, false, localPreferences)

        loyaltyRepository.verifyLoyaltyCard(Quadruplet("", "", "", LocalDate.now()), ZonedDateTime.now())
                .test()
                .assertComplete()
                .assertNoErrors()
    }

    @Test
    fun should_refer_to_cache_when_data_is_in_cache() {
        // Given
        val loyaltyState = LoyaltyState(null, OK)
        given(cache.get(eq("1234567890123456789:Firstname:Lastname"))).willReturn(loyaltyState)

        val loyaltyApi = mock<LoyaltyApi>()
        val loyaltyRepository = NetworkLoyaltyRepository(loyaltyApi, mock(), accountService, cache, false, localPreferences)

        // When
        val test = loyaltyRepository.getLoyaltyInfos("1234567890123456789", "Firstname", "Lastname").test()

        // Then
        test.assertValueCount(1)
                .assertValueAt(0) { it === loyaltyState }

        verify(cache, never()).put(any(), any(), any())
    }

    @Test
    fun should_not_refer_to_cache_when_data_is_in_cache_but_forceLoad() {
        // Given
        val loyaltyApi = mock<LoyaltyApi>()
        val response = LoyaltyResponseJson(
                loyaltyNumber = "loyaltyNumber",
                visitsInProgress = 1,
                minVisitsForBonus = 1,
                currentBonusRate = 1,
                currentBonus = 1,
                balance = 1,
                storeId = "storeId",
                dateTime = "2018-01-05T13:18:00+01:00",
                isResetPeriod = true,
                resetBalance = 125,
                resetBalanceMeasuredDate = "2018-01-05",
                resetEndDate = "2018-01-05",
                bonusSentence = "Bravo !",
                cardStatus = null
        )
        given(loyaltyApi.getLoyaltyInfos(any(), any())).willReturn(Single.just(Response.success(response)))

        val loyaltyRepository = NetworkLoyaltyRepository(loyaltyApi, mock(), accountService, cache, false, localPreferences)

        // When
        val test = loyaltyRepository.getLoyaltyInfos("1234567890123456789", "Firstname", "Lastname", forceLoad = true).test()

        // Then
        test.assertValueCount(1)
                .assertValueAt(0) { it.infos != null && it.infos!!.loyaltyNumber == "loyaltyNumber" }

        verify(cache, never()).get(any())
        verify(cache, once()).put(any(), argThat { it.infos!!.loyaltyNumber == "loyaltyNumber" }, any())
    }

}
