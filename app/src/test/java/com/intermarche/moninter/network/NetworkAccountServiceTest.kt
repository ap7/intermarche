package com.intermarche.moninter.network

import com.google.gson.Gson
import com.intermarche.moninter.data.account.AccountBuilder
import com.intermarche.moninter.network.account.AccountService
import com.intermarche.moninter.network.account.NetworkAccountService
import com.intermarche.moninter.network.account.NetworkAccountService.FieldValidationException
import com.intermarche.moninter.utils.MockServer
import io.reactivex.observers.TestObserver
import okhttp3.mockwebserver.MockResponse
import org.junit.After
import org.junit.Before
import org.junit.Test

class NetworkAccountServiceTest {

    private lateinit var mockServer: MockServer
    private lateinit var httpApiFactory: HttpApiFactory
    private lateinit var accountService: AccountService

    @Before
    fun before() {
        mockServer = MockServer().apply { start() }
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        accountService = NetworkAccountService(httpApiFactory.createHttpAPi(), Gson())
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
        accountService.validateFields(AccountBuilder.createAccount { }).subscribe(observer)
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
        accountService.validateFields(AccountBuilder.createAccount { }).subscribe(observer)
        observer.assertError(UnexpectedException::class.java)

    }

    @Test
    fun should_complete_when_request_successful() {
        mockServer.setDispatcher { MockResponse().setResponseCode(200) }
        val observer = TestObserver<Unit>()
        accountService.validateFields(AccountBuilder.createAccount { }).subscribe(observer)
        observer.assertNoErrors()
        observer.assertComplete()
    }

    @After
    fun after() {
        httpApiFactory.clearCache()
        mockServer.stop()
    }
}