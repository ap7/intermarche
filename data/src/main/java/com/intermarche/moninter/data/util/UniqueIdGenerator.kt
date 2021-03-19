package com.intermarche.moninter.data.util

import android.content.Context
import com.google.android.gms.ads.identifier.AdvertisingIdClient
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Single
import timber.log.Timber
import java.util.UUID

object UniqueIdGenerator {
    private var sessionId: String? = null
    var deviceIdentifier: String? = null
    private const val AD_CLIENT_ID = "AD_CLIENT_ID"
    private const val AD_CLIENT_SHARED_PREF = "AD_CLIENT_SHARED_PREF"

    private fun randomUUID() = UUID.randomUUID().toString()

    fun getSessionId(): String? {
        if (sessionId == null) {
            sessionId = randomUUID()
        }
        return sessionId
    }

    fun determineAdvertisingInfo(context: Context) {
        val adIdClientSharedPref = context.getSharedPreferences(AD_CLIENT_SHARED_PREF, Context.MODE_PRIVATE)
        adIdClientSharedPref.getString(AD_CLIENT_ID, null)?.let {
            deviceIdentifier = it
        } ?: kotlin.run {
            Single.create<String> {
                try {
                    val adInfo = AdvertisingIdClient.getAdvertisingIdInfo(context)
                    it.onSuccess(adInfo.id)
                } catch (e: Exception) {
                    it.onError(e)
                }
            }.subscribeOn(ItmSchedulers.io())
                    .subscribe({
                                   adIdClientSharedPref.edit().putString(AD_CLIENT_ID, it).apply()
                                   deviceIdentifier = it
                               }, {
                                   Timber.e(it)
                               })
        }
    }
}