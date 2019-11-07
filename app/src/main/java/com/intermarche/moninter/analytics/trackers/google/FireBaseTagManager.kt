package com.intermarche.moninter.analytics.trackers.google

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.intermarche.moninter.data.util.TagAnalyticsResponseJson.EventTag
import com.intermarche.moninter.data.util.TagAnalyticsResponseJson.ScreenTAG
import com.intermarche.moninter.data.util.toSlugify

class FireBaseTagManager(private val firebaseAnalytics: FirebaseAnalytics) {

    fun sendScreenTag(screenTAG: ScreenTAG) {
        val bundle = Bundle()
        screenTAG.value.params.forEach {
            val value = it.value
            when (value) {
                is String -> bundle.putString(it.key, value.toSlugify())
                is Double -> bundle.putDouble(it.key, value)
                is Int -> bundle.putInt(it.key, value)
                is Float -> bundle.putFloat(it.key, value)
            }
        }
        firebaseAnalytics.logEvent(screenTAG.value.name, bundle)
    }

    fun sendEventTag(eventTag: EventTag) {
        val bundle = Bundle()
        eventTag.value.params.forEach {
            bundle.putString(it.key, it.value.toString().toSlugify())
        }
        firebaseAnalytics.logEvent(eventTag.value.name, bundle)
    }

}