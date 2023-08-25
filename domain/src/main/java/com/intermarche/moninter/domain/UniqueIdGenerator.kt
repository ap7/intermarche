package com.intermarche.moninter.domain

import io.reactivex.Single

abstract class UniqueIdGenerator {
    var deviceIdentifier: String? = null
    abstract fun getSessionId(): String?
    abstract fun getAdvertisingId(): Single<String>
    abstract suspend fun setup()
    abstract suspend fun getUserAdvertisingIdOrEmpty(): String
}
