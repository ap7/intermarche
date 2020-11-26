package com.intermarche.moninter.analytics.trackers.google

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.intermarche.moninter.analytics.TagContext.Companion.USER_ID_KEY
import com.intermarche.moninter.analytics.TagDebug
import com.intermarche.moninter.analytics.TagManager.EComTag
import com.intermarche.moninter.data.util.TagAnalyticsResponseJson.EventTag
import com.intermarche.moninter.data.util.TagAnalyticsResponseJson.ScreenTAG
import com.intermarche.moninter.featureflipping.DidomiFeatureFlipping

class FireBaseTagManager(private val fireBaseAnalytics: FirebaseAnalytics) {
    companion object {
        const val UNDEFINED_VALUE = "undefined"
    }

    private val screenDebug = object : TagDebug<Pair<String, Bundle>>() {
        override val debugger: String = "screen"
        override fun Pair<String, Bundle>.format(): Pair<String, List<String>> {

            return first to second.keySet().map {
                "$it\n${second[it]} \n"
            }
        }
    }

    private val userDebug = object : TagDebug<Pair<String, String>>() {
        override val debugger: String = "User properties"
        override fun Pair<String, String>.format(): Pair<String, List<String>> = first to listOf(second)
    }

    private val interactionDebug = object : TagDebug<Pair<String, Bundle>>() {
        override val debugger: String = "interaction"
        override fun Pair<String, Bundle>.format(): Pair<String, List<String>> {

            return first to second.keySet().map {
                "$it\n${second[it]} \n"
            }
        }
    }

    private val purchaseDebug = object : TagDebug<Pair<String, Bundle>>() {
        override val debugger: String = "purchase"
        override fun Pair<String, Bundle>.format(): Pair<String, List<String>> {

            return first to second.keySet().map {
                "$it\n${second[it]} \n"
            }
        }
    }

    private val ecomDebug = object : TagDebug<Pair<String, Bundle>>() {
        override val debugger: String = "ecom"
        override fun Pair<String, Bundle>.format(): Pair<String, List<String>> {

            return first to second.keySet().map {
                "$it\n${second[it]} \n"
            }
        }
    }

    fun getDeclaredDebugName() = "GOOGLE ANALYTICS"

    fun getScreenDebug() = screenDebug

    fun getUserDebug() = userDebug

    fun getInteractionDebug() = interactionDebug
    fun getPurchaseDebug() = purchaseDebug
    fun getEcomDebug() = ecomDebug

    fun sendScreenTag(screenTAG: ScreenTAG) {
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

        screenDebug.addTag((screenTAG.name ?: "") to bundle)

        if (DidomiFeatureFlipping.googleAnalyticsEnabled) {
            fireBaseAnalytics.logEvent(screenTAG.value.name, bundle)
        } else {
            queueTag.add(EventTrace(screenTAG.value.name, bundle))
        }
    }

    fun sendUserPropriety(userProperties: MutableMap<String, Any?>) {
        userProperties.forEach {
            val value = it.value
            if (DidomiFeatureFlipping.googleAnalyticsEnabled) {
                if (it.key == USER_ID_KEY) {
                    fireBaseAnalytics.setUserId(it.value.toString())
                    fireBaseAnalytics.setUserProperty("user_id_itm", it.value.toString())
                    userDebug.addTag("user_id_itm" to it.value.toString())
                } else {
                    fireBaseAnalytics.setUserProperty(it.key, value?.toString()
                            ?: UNDEFINED_VALUE)
                    userDebug.addTag(it.key to (value?.toString() ?: UNDEFINED_VALUE))
                }
            } else {
                userPropertiesTrace[it.key] = value?.toString()
                        ?: UNDEFINED_VALUE
                userDebug.addTag("trace ${it.key}" to (value?.toString() ?: UNDEFINED_VALUE))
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
        val bundle = Bundle()
        eventTag.value.params.forEach {
            bundle.putString(it.key, it.value.toString())
        }

        interactionDebug.addTag(eventTag.technicalName to bundle)
        if (DidomiFeatureFlipping.googleAnalyticsEnabled) {
            fireBaseAnalytics.logEvent(eventTag.value.name, bundle)
        } else {
            queueTag.add(EventTrace(eventTag.value.name, bundle))
        }
    }

    fun sendEventName(eventName: String) {
        interactionDebug.addTag(eventName to Bundle())
        fireBaseAnalytics.logEvent(eventName, null)
    }

    fun sendEcomTag(eComTag: EComTag) {
        ecomDebug.addTag(eComTag.name to eComTag.eComBundle)
        if (DidomiFeatureFlipping.googleAnalyticsEnabled) {
            fireBaseAnalytics.logEvent(eComTag.name, eComTag.eComBundle)
        } else {
            queueTag.add(EventTrace(eComTag.name, eComTag.eComBundle))
        }
    }

    fun sendPurchaseTag(orderBundle: Bundle, name: String) {
        purchaseDebug.addTag(name to orderBundle)
        if (DidomiFeatureFlipping.googleAnalyticsEnabled) {
            fireBaseAnalytics.logEvent(name, orderBundle)
        } else {
            queueTag.add(EventTrace(name, orderBundle))
        }
    }

    val queueTag = mutableListOf<EventTrace>()
    var userPropertiesTrace: MutableMap<String, String> = mutableMapOf()
}

data class EventTrace(val name: String, val bundle: Bundle)