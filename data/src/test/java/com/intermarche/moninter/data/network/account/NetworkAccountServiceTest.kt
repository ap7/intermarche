package com.intermarche.moninter.data.network.account

import com.google.gson.Gson
import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.network.IntermarcheOnlinePreferences
import com.intermarche.moninter.data.network.UnexpectedException
import com.intermarche.moninter.data.network.account.management.AccountApi
import com.intermarche.moninter.data.network.account.management.NetworkAccountService
import com.intermarche.moninter.data.network.account.management.NetworkAccountService.FieldValidationException
import com.intermarche.moninter.data.utils.MockServer
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import io.reactivex.observers.TestObserver
import okhttp3.mockwebserver.MockResponse
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import java.util.Locale

@RunWith(MockitoJUnitRunner::class)
class NetworkAccountServiceTest {

    private lateinit var mockServer: MockServer
    private lateinit var httpApiFactory: HttpApiFactory
    private lateinit var accountService: AccountService
    private lateinit var onLinePreferences: OnlinePreferences
    private lateinit var accountApi: AccountApi
    @Mock lateinit var prefsStorage: PreferencesStorage

    @Before
    fun before() {
        mockServer = MockServer().apply { start() }
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        onLinePreferences = IntermarcheOnlinePreferences(prefsStorage, Gson())
        accountApi = httpApiFactory.createHttpAPi<AccountApi>()
        accountService = NetworkAccountService(accountApi, onLinePreferences, listOf(), listOf(), Gson(), Locale.FRANCE)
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
        accountService.validateFields(AccountRequestBuilder.createAccount { }).subscribe(observer)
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
        accountService.validateFields(AccountRequestBuilder.createAccount { }).subscribe(observer)
        observer.assertError(UnexpectedException::class.java)

    }

    @Test
    fun should_complete_when_request_successful() {
        mockServer.setDispatcher { MockResponse().setResponseCode(200) }
        val observer = TestObserver<Unit>()
        accountService.validateFields(AccountRequestBuilder.createAccount { }).subscribe(observer)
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
        accountService.updateAccount("idAccount", AccountRequestBuilder.createAccount { }).subscribe(observer)
        observer.assertNoErrors()
        observer.assertComplete()
    }

    @Test
    fun should_throw_exception_when_update_failed() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(401)
        }
        val observer = TestObserver<Unit>()
        accountService.updateAccount("idAccount", AccountRequestBuilder.createAccount { }).subscribe(observer)
        observer.assertError(Exception::class.java)

    }
}