package com.intermarche.moninter.domain

import android.content.Context
import android.content.SharedPreferences
import io.reactivex.Single
import java.util.UUID

abstract class UniqueIdGenerator() {
    var deviceIdentifier: String? = null
    abstract fun getSessionId(): String?
    abstract fun observeAdvertisingInfo(): Single<String>
}
