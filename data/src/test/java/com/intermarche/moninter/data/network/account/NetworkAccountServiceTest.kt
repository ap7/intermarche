package com.intermarche.moninter.data.network.account

import android.content.SharedPreferences
import com.google.common.truth.Truth.assertThat
import com.google.gson.Gson
import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.network.IntermarcheOnlinePreferences
import com.intermarche.moninter.data.network.account.entity.NewAccountJson
import com.intermarche.moninter.data.network.account.management.NetworkAccountService
import com.intermarche.moninter.data.network.account.management.NetworkAccountService.FieldValidationException
import com.intermarche.moninter.data.network.account.management.willInvalidateToken
import com.intermarche.moninter.data.utils.MockServer
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.PaylineNotConfiguredException
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.UnexpectedException
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.UpdateAccountException
import com.intermarche.moninter.domain.store.SaveUserLoyaltyStoreInteractor
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class NetworkAccountServiceTest {

    private lateinit var mockServer: MockServer
    private lateinit var httpApiFactory: HttpApiFactory
    private lateinit var accountService: AccountService
    private lateinit var onLinePreferences: OnlinePreferences
    private lateinit var accountApi: AccountApi

    @Mock
    private lateinit var prefsStorage: PreferencesStorage

    @Mock
    private lateinit var saveLoyaltyStoreInteractor: SaveUserLoyaltyStoreInteractor

    private val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Mock
    private lateinit var featureFlippingSharedPreferences: SharedPreferences

    @Before
    fun before() {
        mockServer = MockServer().apply { start() }
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        onLinePreferences = IntermarcheOnlinePreferences(prefsStorage, Gson(), mock())
        accountApi = httpApiFactory.createHttpAPi()
        accountService = NetworkAccountService(
            accountApi,
            onLinePreferences,
            saveLoyaltyStoreInteractor,
            listOf(),
            listOf(),
            Gson(),
            testDispatcher,
        )
        FeatureFlippingLocal.init(featureFlippingSharedPreferences)
    }

    @After
    fun after() {
        httpApiFactory.clearCache()
        mockServer.stop()
    }

    @Test
    fun should_parse_bad_request_errors() = runTest {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(400).setBody(
                "{\n" + "\t\"errors\": [{\n" +
                    "\t\t\"code\": \"EMAIL_ALREADY_USED\",\n" +
                    "\t\t\"message\": \"The email acthg@yopmail.com is already used\"\n" +
                    "\t}]\n" + "}",
            )
        }
        val res = accountService.validateCredentials("email", null, "recaptcha")
        assertThat(res.isFailure).isTrue()
        assertThat(res.exceptionOrNull()).isInstanceOf(FieldValidationException::class.java)
        assertThat((res.exceptionOrNull() as FieldValidationException).code)
            .isEqualTo("EMAIL_ALREADY_USED")
    }

    @Test
    fun should_throw_unexpected_exception_when_parsing_fail() = runTest {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(400).setBody(
                """
            [
                {
                  "code": "erreur.civilite.valide",
                  "message": "L'identifiant de civilité est incorrect.",
                }
            ]
            """,
            )
        }
        val res = accountService.validateCredentials("email", null, "recaptcha")
        assertThat(res.isFailure).isTrue()
        assertThat(res.exceptionOrNull()).isInstanceOf(UnexpectedException::class.java)
    }

    @Test
    fun should_complete_when_request_successful() = runTest {
        mockServer.setDispatcher { MockResponse().setResponseCode(200) }
        val res = accountService.validateCredentials("email", null, "recaptcha")
        assertThat(res.isSuccess).isTrue()
    }

    @Test
    fun should_complete_when_update_request_successful() = runTest(testDispatcher) {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(200).setBody(
                """
                {
                "civilite": "1",
                "nom": "DUPONT",
                "prenom": "Yop",
                "dateN": "15/01/1982"
                }
            """,
            )
        }
        val result = accountService.updateAccountNew(
            "idAccount",
            AccountRequestBuilder.createAccountRequest { },
        )
        assertThat(result.isSuccess).isTrue()
    }

    @Test
    fun should_throw_exception_when_update_failed() = runTest(testDispatcher) {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(401)
        }
        val result = accountService.updateAccountNew(
            "idAccount",
            AccountRequestBuilder.createAccountRequest { },
        )
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(Exception::class.java)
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
    fun should_get_error_after_creation_account_failure() = runTest {
        // given
        val accountRequest = AccountRequestBuilder.createAccountRequest { storeId = "aNewStore" }
        mockServer.setDispatcher {
            MockResponse().setResponseCode(400)
        }
        // when
        val result = accountService.createAccount(accountRequest)
        // then
        Assert.assertTrue(result.isFailure)
        assertThat(result.exceptionOrNull()).isInstanceOf(Exception::class.java)
    }

    @Test
    fun should_wrap_error_when_updateAccount_and_response_has_an_API_message() =
        runTest(testDispatcher) {
            // Given
            val accountRequest =
                AccountRequestBuilder.createAccountRequest { storeId = "aNewStore" }
            mockServer.setDispatcher {
                MockResponse().setResponseCode(400)
                    .setBody(
                        "{\"code\":\"erreur.id.mdp.inconnu\"," +
                            "\"message\":\"L'identifiant ou le mot de passe est inconnu.\"}",
                    )
            }

            // When
            val result = accountService.updateAccountNew("accountId", accountRequest)

            // Then
            assertThat(result.exceptionOrNull()).isInstanceOf(UpdateAccountException::class.java)
            assertThat((result.exceptionOrNull() as UpdateAccountException).apiErrorMessage)
                .isEqualTo("L'identifiant ou le mot de passe est inconnu.")
        }

    @Test
    fun should_wrap_an_other_error_when_updateAccount_and_response_has_an_API_message() =
        runTest(testDispatcher) {
            // Given
            val accountRequest =
                AccountRequestBuilder.createAccountRequest { storeId = "aNewStore" }
            mockServer.setDispatcher {
                MockResponse().setResponseCode(400)
                    .setBody(
                        "{ \"err\": [{ \"code\": \"erreur.email.unique\"," +
                            " \"message\": \"Il existe déjà un compte avec cet email.\"," +
                            " \"champs\": [] }]}",
                    )
            }

            // When
            val result = accountService.updateAccountNew("accountId", accountRequest)

            // Then
            assertThat(result.exceptionOrNull()).isInstanceOf(UpdateAccountException::class.java)
            assertThat((result.exceptionOrNull() as UpdateAccountException).apiErrorMessage)
                .isEqualTo("Il existe déjà un compte avec cet email.")
        }

    @Test
    fun should_write_account_into_and_fid_store_prefs_when_fetch_succeeded() {
        // Given
        val api = mock<AccountApi>()
        val accountJson = NewAccountJson(
            email = "email",
            gender = "1",
            firstName = "first",
            lastName = "last",
            birthdate = null,
            phoneNumber = null,
            mobileNumber = null,
            accountAddress = NewAccountJson.NewAddressJson(
                isMainAddress = true,
                type = NewAccountJson.AddressType.BILLING,
                floor = null,
                address = null,
                building = null,
                sublocality = null,
                postalCode = null,
                city = null,
                country = null,
            ),
            optins = null,
            optouts = null,
            companyName = null,
            storeId = "12345",
            loyaltyCard = NewAccountJson.LoyaltyCardJson(
                "123456789",
                "",
                0,
            ),
            profileType = Account.ProfileType.NATURAL,
            userId = "accountId",
            nif = null,
            siren = null,
        )
        given(api.getAccount(eq("accountId"))).willReturn(Single.just(accountJson))
        val onlinePreferences = mock<OnlinePreferences>()
        val service = NetworkAccountService(
            accountApi = api,
            onlinePreferences = onlinePreferences,
            saveLoyaltyStoreInteractor = saveLoyaltyStoreInteractor,
            genders = emptyList(),
            countries = emptyList(),
            gson = mock(),
        )

        // When
        val test = service.fetchAccount("accountId").test()

        // Then
        test.assertNoErrors().assertValueCount(1).assertValueAt(0) { it.email == "email" }
        verify(onlinePreferences).saveAccount(argThat { it.email == "email" })
        verify(saveLoyaltyStoreInteractor, once()).execute(eq("12345"))
    }

    @Test
    fun should_write_account_into_prefs_when_fetch_succeeded() {
        // Given
        val api = mock<AccountApi>()
        val accountJson = NewAccountJson(
            email = "email",
            gender = "1",
            firstName = "first",
            lastName = "last",
            birthdate = null,
            phoneNumber = null,
            mobileNumber = null,
            accountAddress = null,
            optins = null,
            optouts = null,
            companyName = null,
            storeId = "12345",
            loyaltyCard = null,
            profileType = Account.ProfileType.NATURAL,
            userId = "accountId",
            nif = null,
            siren = null,
        )
        given(api.getAccount(eq("accountId"))).willReturn(Single.just(accountJson))
        val onlinePreferences = mock<OnlinePreferences>()
        val service = NetworkAccountService(
            accountApi = api,
            onlinePreferences = onlinePreferences,
            saveLoyaltyStoreInteractor = saveLoyaltyStoreInteractor,
            genders = emptyList(),
            countries = emptyList(),
            gson = mock(),
        )

        // When
        val test = service.fetchAccount("accountId").test()

        // Then
        test.assertNoErrors().assertValueCount(1).assertValueAt(0) { it.email == "email" }
        verify(onlinePreferences).saveAccount(argThat { it.email == "email" })
        verify(saveLoyaltyStoreInteractor, never()).execute(any<String>())
    }

    @Test
    fun should_throw_PaylineNotConfiguredException_when_parsing_fail() = runTest {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(400).setBody(
                "{\n" + "\t\"errors\": [{\n" +
                    "\t\t\"code\": \"REFUSED\",\n" +
                    "\t\t\"message\": \"Requested function not available\"\n" +
                    "\t}]\n" + "}",
            )
        }
        val res = accountService.getPELWalletUrl(
            "firstname",
            "lastname",
            "accountId",
            "storeId",
        )
        assertThat(res.isFailure).isTrue()
        assertThat(res.exceptionOrNull()).isInstanceOf(PaylineNotConfiguredException::class.java)
    }

    @Test
    fun should_get_wallet_url() = runTest {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(200).setBody(
                """
                     {
                     "redirectURL" : "url"
                     }
                """,
            )
        }
        val res = accountService.getPELWalletUrl(
            "firstname",
            "lastname",
            "accountId",
            "storeId",
        )
        assertThat(res.isSuccess).isTrue()
        assertThat(res.getOrNull()).isEqualTo("url")
    }
}
