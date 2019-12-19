package com.intermarche.moninter.analytics.trackers.google

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.intermarche.moninter.analytics.TagContext.Companion.USER_ID_KEY
import com.intermarche.moninter.analytics.TagManager.EComTag
import com.intermarche.moninter.data.analytics.trackers.DidomiFeatureFlipping
import com.intermarche.moninter.data.util.TagAnalyticsResponseJson.EventTag
import com.intermarche.moninter.data.util.TagAnalyticsResponseJson.ScreenTAG
import com.intermarche.moninter.data.util.toSlugify
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping

class FireBaseTagManager(private val fireBaseAnalytics: FirebaseAnalytics) {
    companion object {
        const val UNDEFINED_VALUE = "undefined"
    }

    fun sendScreenTag(screenTAG: ScreenTAG) {
        if (LocalFeatureFlipping.isGoogleAnalyticsEnabled()) {

            val bundle = Bundle()
            screenTAG.value.params.forEach {
                val value = it.value
                when (value) {
                    is String -> bundle.putString(it.key, value)
                    is Double -> bundle.putDouble(it.key, value)
                    is Int -> bundle.putInt(it.key, value)
                    is Float -> bundle.putFloat(it.key, value)
                    null -> bundle.putString(it.key, UNDEFINED_VALUE)
                }
            }

            if (DidomiFeatureFlipping.googleAnalyticsEnabled) {
                fireBaseAnalytics.logEvent(screenTAG.value.name, bundle)
            } else {
                queueTag.add(EventTrace(screenTAG.value.name, bundle))
            }
        }
    }

    fun sendUserPropriety(userProperties: MutableMap<String, Any?>) {
        if (LocalFeatureFlipping.isGoogleAnalyticsEnabled()) {
            userProperties.forEach {
                val value = it.value
                if (DidomiFeatureFlipping.googleAnalyticsEnabled) {
                    if (it.key == USER_ID_KEY) {
                        fireBaseAnalytics.setUserId(it.value.toString())
                        fireBaseAnalytics.setUserProperty("user_id_itm", it.value.toString())
                    } else {
                        fireBaseAnalytics.setUserProperty(it.key, value?.toString()
                                ?: UNDEFINED_VALUE)
                    }
                } else {
                    userPropertiesTrace[it.key] = value?.toString()
                            ?: UNDEFINED_VALUE
                }
            }
        }
    }

    init {
        DidomiFeatureFlipping.googleAnalyticsEnableListener = {
            if (it) {
                if (queueTag.isNotEmpty()) {
                    queueTag.forEachIndexed { index, eventTrace ->
                        fireBaseAnalytics.logEvent(eventTrace.name, eventTrace.bundle)
                    }
                    queueTag.clear()
                }
                userPropertiesTrace.forEach { entry ->
                    fireBaseAnalytics.setUserProperty(entry.key, entry.value)
                }
                userPropertiesTrace = mutableMapOf()
            }
        }

    }

    fun sendEventTag(eventTag: EventTag) {
        if (LocalFeatureFlipping.isGoogleAnalyticsEnabled()) {
            val bundle = Bundle()
            eventTag.value.params.forEach {
                bundle.putString(it.key, it.value.toString())
            }
            if (DidomiFeatureFlipping.googleAnalyticsEnabled) {
                fireBaseAnalytics.logEvent(eventTag.value.name, bundle)
            } else {
                queueTag.add(EventTrace(eventTag.value.name, bundle))
            }
        }
    }

    fun sendEcomTag(eComTag: EComTag) {
        if (LocalFeatureFlipping.isGoogleAnalyticsEnabled() && DidomiFeatureFlipping.googleAnalyticsEnabled) {
            if (DidomiFeatureFlipping.googleAnalyticsEnabled) {
                fireBaseAnalytics.logEvent(eComTag.name, eComTag.eComBundle)
            } else {
                queueTag.add(EventTrace(eComTag.name, eComTag.eComBundle))
            }
        }
    }
    fun sendPurchaseTag(orderBundle : Bundle,name: String){
        if (LocalFeatureFlipping.isGoogleAnalyticsEnabled() && DidomiFeatureFlipping.googleAnalyticsEnabled) {
            if (DidomiFeatureFlipping.googleAnalyticsEnabled) {
                fireBaseAnalytics.logEvent(name, orderBundle)
            } else {
                queueTag.add(EventTrace(name, orderBundle))
            }
        }
    }

    val queueTag = mutableListOf<EventTrace>()
    var userPropertiesTrace: MutableMap<String, String> = mutableMapOf()
}

data class EventTrace(val name: String, val bundle: Bundle)