package com.intermarche.moninter.data

import android.content.Context
import android.content.SharedPreferences
import com.google.android.gms.ads.identifier.AdvertisingIdClient
import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.utils.runSuspendCatching
import io.reactivex.Single
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.rx2.rxSingle
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.UUID

class UniqueIdGeneratorImp(
    private val context: Context,
    val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : UniqueIdGenerator() {
    private var sessionId: String? = null

    companion object {
        private const val AD_CLIENT_ID = "AD_CLIENT_ID"
        private const val AD_CLIENT_SHARED_PREF = "AD_CLIENT_SHARED_PREF"
    }

    private val adIdClientSharedPref: SharedPreferences =
        context.getSharedPreferences(AD_CLIENT_SHARED_PREF, Context.MODE_PRIVATE)

    private fun randomUUID() = UUID.randomUUID().toString()

    override fun getSessionId(): String? {
        if (sessionId == null) {
            sessionId = randomUUID()
        }
        return sessionId
    }

    override fun getAdvertisingId(): Single<String> {
        return rxSingle {
            getUserAdvertisingIdOrEmpty()
        }
    }

    override suspend fun getUserAdvertisingIdOrEmpty(): String {
        if (deviceIdentifier.isNullOrBlank()) {
            setup()
        }
        Timber.e("deviceIdentifier :$deviceIdentifier")
        return deviceIdentifier ?: ""
    }

    override suspend fun setup() {
        withContext(backgroundDispatcher) {
            runSuspendCatching {
                val id = adIdClientSharedPref.getString(AD_CLIENT_ID, null)
                    ?: AdvertisingIdClient.getAdvertisingIdInfo(context).id
                if (id != null) {
                    deviceIdentifier = id
                    adIdClientSharedPref.edit().putString(AD_CLIENT_ID, id).apply()
                }
            }
        }
    }
}
