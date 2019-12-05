package com.intermarche.moninter.analytics.trackers.google

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.analytics.TagManager.EComTag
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
                    is String -> bundle.putString(it.key, value.toSlugify())
                    is Double -> bundle.putDouble(it.key, value)
                    is Int -> bundle.putInt(it.key, value)
                    is Float -> bundle.putFloat(it.key, value)
                    null -> bundle.putString(it.key, UNDEFINED_VALUE)
                }
            }
            fireBaseAnalytics.logEvent(screenTAG.value.name, bundle)
        }
    }

    fun sendUserPropriety(userProperties: MutableMap<String, Any?>) {
        if (LocalFeatureFlipping.isGoogleAnalyticsEnabled()) {
            userProperties.forEach {
                val value = it.value
                fireBaseAnalytics.setUserProperty(it.key, value?.toString() ?: UNDEFINED_VALUE)
            }
        }
    }

    fun sendEventTag(eventTag: EventTag) {
        if (LocalFeatureFlipping.isGoogleAnalyticsEnabled()) {
            val bundle = Bundle()
            eventTag.value.params.forEach {
                bundle.putString(it.key, it.value.toString().toSlugify())
            }
            fireBaseAnalytics.logEvent(eventTag.value.name, bundle)
        }
    }

    fun sendEcomTag(eComTag: EComTag) {
        if (LocalFeatureFlipping.isGoogleAnalyticsEnabled()) {
            fireBaseAnalytics.logEvent(eComTag.name, eComTag.eComBundle)
        }
    }

}