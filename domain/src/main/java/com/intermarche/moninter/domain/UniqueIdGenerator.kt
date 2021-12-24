package com.intermarche.moninter.domain

import io.reactivex.Single

abstract class UniqueIdGenerator() {
    var deviceIdentifier: String? = null
    abstract fun getSessionId(): String?
    abstract fun observeAdvertisingInfo(): Single<String>
}
