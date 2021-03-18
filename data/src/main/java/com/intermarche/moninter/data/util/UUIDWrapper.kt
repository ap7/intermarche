package com.intermarche.moninter.data.util

import java.util.UUID

object UUIDWrapper {
    private var sessionId: String? = null

    fun randomUUID() = UUID.randomUUID().toString()

    fun getSessionId(): String? {
        if (sessionId == null) {
            sessionId = randomUUID()
        }
        return sessionId
    }
}