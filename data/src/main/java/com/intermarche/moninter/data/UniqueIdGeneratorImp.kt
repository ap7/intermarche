package com.intermarche.moninter.data

import android.content.Context
import android.content.SharedPreferences
import com.google.android.gms.ads.identifier.AdvertisingIdClient
import com.intermarche.moninter.domain.UniqueIdGenerator
import io.reactivex.Single
import java.util.UUID
import timber.log.Timber

class UniqueIdGeneratorImp(private val context: Context) : UniqueIdGenerator() {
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

    override fun observeAdvertisingInfo(): Single<String> {
        val storedId = adIdClientSharedPref.getString(AD_CLIENT_ID, null)
        return if (storedId != null) {
            Single.just(storedId)
        } else {
            Single.create<String> {
                try {
                    val adInfo = AdvertisingIdClient.getAdvertisingIdInfo(context)
                    it.onSuccess(adInfo.id)
                } catch (e: Exception) {
                    it.onError(e)
                }
            }.map {
                adIdClientSharedPref.edit().putString(AD_CLIENT_ID, it).apply()
                it
            }
        }.map {
            deviceIdentifier = it
            Timber.e("deviceIdentifier :$deviceIdentifier")
            it
        }
    }
}
