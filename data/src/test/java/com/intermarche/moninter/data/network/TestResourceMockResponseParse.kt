package com.intermarche.moninter.data.network

import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.RecordedRequest
import okio.Buffer

object TestResourceMockResponseParse {
    fun createDefaultMockResponse(
        request: RecordedRequest,
        fileName: String,
        pathMatcher: String,
    ): MockResponse = request.path?.takeIf { it.contains(pathMatcher) }?.let { _ ->
        createMockResponseFromTestResource(fileName)
    } ?: MockResponse().setResponseCode(404)

    fun createMockResponseFromTestResource(fileName: String): MockResponse =
        TestResourceMockResponseParse::class.java.classLoader?.getResourceAsStream(fileName)
            ?.use { stream ->
                MockResponse().setResponseCode(200).setBody(Buffer().readFrom(stream))
            }
            ?: MockResponse().setResponseCode(404)
}
