package com.intermarche.moninter.utils

import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest

class MockServer {
    private val server = MockWebServer().apply {
        setDispatcher(DefaultTestDispatcher())
    }

    val baseUrl: String
        get() = server.url("/").toString()

    fun start() {
        server.start()
    }

    fun stop() {
        server.shutdown()
    }

    fun setDispatcher(f: (RecordedRequest) -> MockResponse) {
        server.setDispatcher(object : Dispatcher() {
            override fun dispatch(request: RecordedRequest) = f(request)
        })
    }

    fun takeRequest(): RecordedRequest {
        return server.takeRequest()
    }

    class DefaultTestDispatcher : Dispatcher() {
        override fun dispatch(request: RecordedRequest?): MockResponse {
            return MockResponse().setResponseCode(200)
        }

    }
}