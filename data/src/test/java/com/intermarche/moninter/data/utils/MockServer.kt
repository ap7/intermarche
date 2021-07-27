package com.intermarche.moninter.data.utils

import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.rules.ExternalResource

class MockServer : ExternalResource() {

    private fun buildMockServer(): MockWebServer {
        System.setProperty("javax.net.ssl.trustStore", "NONE")
        return MockWebServer().apply {
            setDispatcher(DefaultTestDispatcher())
        }
    }

    private val server = buildMockServer()

    val baseUrl: String
        get() = server.url("/").toString()

    val appversioningBaseUrl: String
        get() = server.url("/mobileversions/develop/").toString()

    fun start() {
        server.start()
    }

    fun stop() {
        server.shutdown()
    }

    override fun before() {
        start()
    }

    override fun after() {
        stop()
    }

    fun setDispatcher(f: (RecordedRequest) -> MockResponse) {
        server.setDispatcher(object : Dispatcher() {
            override fun dispatch(request: RecordedRequest) = f(request)
        })
    }

    fun takeRequest(): RecordedRequest {
        return server.takeRequest() ?: throw IllegalStateException("Call Start before")
    }

    class DefaultTestDispatcher : Dispatcher() {
        override fun dispatch(request: RecordedRequest?): MockResponse {
            return MockResponse().setResponseCode(200)
        }

    }
}
