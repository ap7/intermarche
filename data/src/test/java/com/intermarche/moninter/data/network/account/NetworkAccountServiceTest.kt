package com.intermarche.moninter.data.network.account

import android.content.SharedPreferences
import com.google.common.truth.Truth.assertThat
import com.google.gson.Gson
import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.network.IntermarcheOnlinePreferences
import com.intermarche.moninter.data.network.UnexpectedException
import com.intermarche.moninter.data.network.account.management.AccountApi
import com.intermarche.moninter.data.network.account.management.AccountJson
import com.intermarche.moninter.data.network.account.management.NetworkAccountService
import com.intermarche.moninter.data.network.account.management.NetworkAccountService.FieldValidationException
import com.intermarche.moninter.data.network.account.management.willInvalidateToken
import com.intermarche.moninter.data.utils.MockServer
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.UpdateAccountException
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.NETWORK_ERROR_CODE_DISPLAY
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.domain.store.SaveUserLoyaltyStoreInteractor
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import okhttp3.mockwebserver.MockResponse
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class NetworkAccountServiceTest {

    private lateinit var mockServer: MockServer
    private lateinit var httpApiFactory: HttpApiFactory
    private lateinit var accountService: AccountService
    private lateinit var onLinePreferences: OnlinePreferences
    private lateinit var accountApi: AccountApi
    @Mock private lateinit var prefsStorage: PreferencesStorage
    @Mock private lateinit var authStateManager: AuthStateManager
    @Mock private lateinit var saveLoyaltyStoreInteractor: SaveUserLoyaltyStoreInteractor

    @Before
    fun before() {
        mockServer = MockServer().apply { start() }
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        onLinePreferences = IntermarcheOnlinePreferences(prefsStorage, Gson())
        accountApi = httpApiFactory.createHttpAPi()
        accountService = NetworkAccountService(accountApi, authStateManager, onLinePreferences, saveLoyaltyStoreInteractor, listOf(), listOf(), Gson())
    }

    @After
    fun after() {
        httpApiFactory.clearCache()
        mockServer.stop()
    }

    @Test
    fun should_parse_bad_request_errors() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(400).setBody("""
            {
              "err": [
                {
                  "code": "erreur.civilite.valide",
                  "message": "L'identifiant de civilité est incorrect.",
                  "champs": [
                    "civilite"
                  ]
                }
              ]
            }
            """)
        }
        val observer = TestObserver<Unit>()
        accountService.validateFields(AccountRequestBuilder.createAccountRequest { }).subscribe(observer)
        observer.assertError(FieldValidationException::class.java)
        observer.assertError {
            it is FieldValidationException
                    && it.errors.size == 1
                    && it.errors[0].code == "erreur.civilite.valide"
                    && it.errors[0].message == "L'identifiant de civilité est incorrect."

        }
    }

    @Test
    fun should_throw_unexpected_exception_when_parsing_fail() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(400).setBody("""
            [
                {
                  "code": "erreur.civilite.valide",
                  "message": "L'identifiant de civilité est incorrect.",
                }
            ]
            """)
        }
        val observer = TestObserver<Unit>()
        accountService.validateFields(AccountRequestBuilder.createAccountRequest { }).subscribe(observer)
        observer.assertError(UnexpectedException::class.java)

    }

    @Test
    fun should_complete_when_request_successful() {
        mockServer.setDispatcher { MockResponse().setResponseCode(200) }
        val observer = TestObserver<Unit>()
        accountService.validateFields(AccountRequestBuilder.createAccountRequest { }).subscribe(observer)
        observer.assertNoErrors()
        observer.assertComplete()
    }

    @Test
    fun should_complete_when_update_request_successful() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(200).setBody("""
                {
                "civilite": "1",
                "nom": "DUPONT",
                "prenom": "Yop",
                "dateN": "15/01/1982"
                }
            """)
        }
        val observer = TestObserver<Unit>()
        accountService.updateAccount("idAccount", AccountRequestBuilder.createAccountRequest { }).subscribe(observer)
        observer.assertNoErrors()
        observer.assertComplete()
    }

    @Test
    fun should_throw_exception_when_update_failed() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(401)
        }
        val observer = TestObserver<Unit>()
        accountService.updateAccount("idAccount", AccountRequestBuilder.createAccountRequest { }).subscribe(observer)
        observer.assertError(Exception::class.java)

    }

    @Test
    fun should_ask_for_fresh_token_when_updating_store() {
        //given
        mockServer.setDispatcher {
            MockResponse().setResponseCode(200).setBody("""
                {
                "civilite": "1",
                "nom": "DUPONT",
                "prenom": "Yop",
                "dateN": "15/01/1982"
                }
            """)
        }
        val accountRequest = AccountRequestBuilder.createAccountRequest { storeId = "aNewStore" }
        //when
        accountService.updateAccount("idAccount", accountRequest).test()
        //then
        verify(authStateManager, once()).askForAFreshToken()
    }

    @Test
    fun should_not_ask_for_fresh_token_if_not_updating_store() {
        //given
        mockServer.setDispatcher {
            MockResponse().setResponseCode(200).setBody("""
                {
                "civilite": "1",
                "nom": "DUPONT",
                "prenom": "Yop",
                "dateN": "15/01/1982"
                }
            """)
        }
        val accountRequest = AccountRequestBuilder.createAccountRequest { storeId = null }
        //when
        accountService.updateAccount("idAccount", accountRequest).test()
        //then
        verify(authStateManager, never()).askForAFreshToken()
    }

    @Test
    fun should_an_update_store_request_invalidate_token() {
        val accountRequest = AccountRequestBuilder.createAccountRequest { storeId = "aStore" }
        assertThat(accountRequest.willInvalidateToken()).isTrue()
    }

    @Test
    fun should_an_update_request_without_store_not_invalidate_token() {
        val accountRequest = AccountRequestBuilder.createAccountRequest { storeId = null }
        assertThat(accountRequest.willInvalidateToken()).isFalse()
    }

    @Test
    fun should_complete_after_creation_account() {
        //given
        val accountRequest = AccountRequestBuilder.createAccountRequest { storeId = "aNewStore" }
        //when
        val testObserver = accountService.createAccount(accountRequest).test()
        //then
        testObserver.assertComplete()
    }

    @Test
    fun should_get_error_after_creation_account_failure() {
        //given
        val accountRequest = AccountRequestBuilder.createAccountRequest { storeId = "aNewStore" }
        mockServer.setDispatcher {
            MockResponse().setResponseCode(400)
        }
        //when
        val testObserver = accountService.createAccount(accountRequest).test()
        //then
        testObserver.assertError(Exception::class.java)
    }

    @Test
    fun should_wrap_error_when_updateAccount_and_response_has_an_API_message() {
        // Given
        val accountRequest = AccountRequestBuilder.createAccountRequest { storeId = "aNewStore" }
        mockServer.setDispatcher {
            MockResponse().setResponseCode(400).setBody("{\"code\":\"erreur.id.mdp.inconnu\",\"message\":\"L'identifiant ou le mot de passe est inconnu.\"}")
        }

        // When
        val testObserver = accountService.updateAccount("accountId", accountRequest).test()

        // Then
        testObserver
                .assertError { it is UpdateAccountException && it.apiErrorMessage == "L'identifiant ou le mot de passe est inconnu." }
    }

    @Test
    fun should_wrap_an_other_error_when_updateAccount_and_response_has_an_API_message() {
        // Given
        val accountRequest = AccountRequestBuilder.createAccountRequest { storeId = "aNewStore" }
        mockServer.setDispatcher {
            MockResponse().setResponseCode(400).setBody("{ \"err\": [{ \"code\": \"erreur.email.unique\", \"message\": \"Il existe déjà un compte avec cet email.\", \"champs\": [] }]}")
        }

        // When
        val testObserver = accountService.updateAccount("accountId", accountRequest).test()

        // Then
        testObserver
                .assertError { it is UpdateAccountException && it.apiErrorMessage == "Il existe déjà un compte avec cet email." }
    }

    @Test
    fun should_write_account_into_and_fid_store_prefs_when_fetch_succeeded() {
        // Given
        val api = mock<AccountApi>()
        val accountJson = AccountJson(
                email = "email",
                password = "password",
                oldPassword = "old",
                gender = 1,
                firstName = "first",
                lastName = "last",
                birthDate = null,
                phone = null,
                cellPhone = null,
                floor = null,
                address = null,
                building = null,
                sublocality = null,
                postCode = null,
                city = null,
                country = null,
                optins = null,
                corporation = null,
                storeId = null,
                loyaltyStoreId = "12345",
                loyaltyCardNumber = "123456789",
                isCreatingLoyaltyCard = false,
                loyaltyCardStatus = 0,
                addressValidationStatus = 0,
                addressValidationDate = null,
                emailValidationDate = null
        )
        given(api.getAccount(eq("accountId"))).willReturn(Single.just(accountJson))
        val onlinePreferences = mock<OnlinePreferences>()
        val service = NetworkAccountService(
                accountApi = api,
                authStateManager = mock(),
                onlinePreferences = onlinePreferences,
                saveLoyaltyStoreInteractor = saveLoyaltyStoreInteractor,
                genders = emptyList(),
                countries = emptyList(),
                gson = mock()
        )

        // When
        val test = service.fetchAccount("accountId").test()

        // Then
        test.assertNoErrors()
                .assertValueCount(1)
                .assertValueAt(0) { it.email == "email" }
        verify(onlinePreferences).saveAccount(argThat { it.email == "email" })
        verify(saveLoyaltyStoreInteractor, once()).execute(eq("12345"))
    }

    @Test
    fun should_write_account_into_prefs_when_fetch_succeeded() {
        // Given
        val api = mock<AccountApi>()
        val accountJson = AccountJson(
                email = "email",
                password = "password",
                oldPassword = "old",
                gender = 1,
                firstName = "first",
                lastName = "last",
                birthDate = null,
                phone = null,
                cellPhone = null,
                floor = null,
                address = null,
                building = null,
                sublocality = null,
                postCode = null,
                city = null,
                country = null,
                optins = null,
                corporation = null,
                storeId = null,
                loyaltyStoreId = null,
                loyaltyCardNumber = null,
                isCreatingLoyaltyCard = false,
                loyaltyCardStatus = 0,
                addressValidationStatus = 0,
                addressValidationDate = null,
                emailValidationDate = null
        )
        given(api.getAccount(eq("accountId"))).willReturn(Single.just(accountJson))
        val onlinePreferences = mock<OnlinePreferences>()
        val service = NetworkAccountService(
                accountApi = api,
                authStateManager = mock(),
                onlinePreferences = onlinePreferences,
                saveLoyaltyStoreInteractor = saveLoyaltyStoreInteractor,
                genders = emptyList(),
                countries = emptyList(),
                gson = mock()
        )

        // When
        val test = service.fetchAccount("accountId").test()

        // Then
        test.assertNoErrors()
                .assertValueCount(1)
                .assertValueAt(0) { it.email == "email" }
        verify(onlinePreferences).saveAccount(argThat { it.email == "email" })
        verify(saveLoyaltyStoreInteractor, never()).execute(any<String>())
    }
}