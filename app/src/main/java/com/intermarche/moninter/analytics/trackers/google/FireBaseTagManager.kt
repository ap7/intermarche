package com.intermarche.moninter.analytics.trackers.google

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import androidx.preference.PreferenceManager
import com.google.firebase.analytics.FirebaseAnalytics
import com.intermarche.moninter.analytics.TagContext.Companion.USER_ID_KEY
import com.intermarche.moninter.analytics.TagContext.Companion.USER_ID_RCU_SHA256
import com.intermarche.moninter.analytics.TagContext.Companion.USER_ID_SHA256_KEY
import com.intermarche.moninter.analytics.TagDebug
import com.intermarche.moninter.analytics.TagManager.EComTag
import com.intermarche.moninter.app.MonInterApplication.Companion.CONSENT_KEY
import com.intermarche.moninter.data.util.TagAnalyticsResponseJson.EventTag
import com.intermarche.moninter.data.util.TagAnalyticsResponseJson.ScreenTAG
import com.intermarche.moninter.domain.dmp.DmpTagUseCase
import com.intermarche.moninter.featureflipping.DidomiFeatureFlipping
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.didomi.sdk.Didomi
import java.util.Collections
import timber.log.Timber

class FireBaseTagManager(
    private val fireBaseAnalytics: FirebaseAnalytics,
    private val dmpTagUseCase: DmpTagUseCase,
    context: Context
) {
    companion object {
        const val UNDEFINED_VALUE = "undefined"
    }

    private val consentValue =
        PreferenceManager.getDefaultSharedPreferences(context).getString(CONSENT_KEY, null)
    private var userProperties = Collections.synchronizedMap(mutableMapOf<String, Any?>())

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
        override fun Pair<String, String>.format(): Pair<String, List<String>> =
            first to listOf(second)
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

    init {
        fireBaseAnalytics.setAnalyticsCollectionEnabled(false)
        DidomiFeatureFlipping.googleAnalyticsEnableListener = {
            fireBaseAnalytics.setAnalyticsCollectionEnabled(it)
            if (it) {
                if (queueTag.isNotEmpty()) {
                    queueTag.forEachIndexed { index, eventTrace ->
                        fireBaseAnalytics.logEvent(eventTrace.name, eventTrace.bundle)
                        sendDmpTag(eventTrace.name, eventTrace.bundle)
                    }
                    queueTag.clear()
                }
                userPropertiesTrace.forEach { entry ->
                    fireBaseAnalytics.setUserProperty(entry.key, entry.value)
                }
                userPropertiesTrace = mutableMapOf()
            }
        }

        DidomiFeatureFlipping.dmpEnabledListener = { isEnabled ->
            if (isEnabled) {
                dmpTagQueue.forEach {
                    sendDmpTag(it.name, it.bundle)
                }
                dmpTagQueue.clear()
            }
        }
    }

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

        screenDebug.addTag(screenTAG.name to bundle)

        if (DidomiFeatureFlipping.googleAnalyticsEnabled) {
            fireBaseAnalytics.logEvent(screenTAG.value.name, bundle)
        } else {
            queueTag.add(EventTrace(screenTAG.value.name, bundle))
        }
        sendDmpTag(screenTAG.value.name, bundle)
    }

    @SuppressLint("CheckResult")
    fun sendDmpTag(eventType: String, bundle: Bundle) {
        if (FeatureFlippingConfig.isWeboramaEnabled()) {
            if (DidomiFeatureFlipping.dmpEnabled) {
                synchronized(userProperties) {
                    dmpTagUseCase.sendTag(
                        consentValue,
                        Didomi.getInstance().isConsentRequired,
                        bundle,
                        userIdRcuSha256 = userProperties[USER_ID_RCU_SHA256] as? String,
                        userIdSha256 = userProperties[USER_ID_SHA256_KEY] as? String,
                        eventType = eventType
                    )
                        .subscribe({
                        }, {
                            Timber.e(it.toString())
                        })
                }
            } else {
                dmpTagQueue.add(EventTrace(eventType, bundle))
            }
        }
    }

    fun sendUserPropriety(newUserProperties: MutableMap<String, Any?>) {
        synchronized(userProperties) {
            userProperties.clear()
            userProperties.putAll(newUserProperties)
            userProperties.forEach {
                val value = it.value
                if (DidomiFeatureFlipping.googleAnalyticsEnabled) {
                    if (it.key == USER_ID_KEY) {
                        fireBaseAnalytics.setUserId(it.value.toString())
                        fireBaseAnalytics.setUserProperty("user_id_itm", it.value.toString())
                        userDebug.addTag("user_id_itm" to it.value.toString())
                    } else {
                        fireBaseAnalytics.setUserProperty(
                            it.key,
                            value?.toString()
                                ?: UNDEFINED_VALUE
                        )
                        userDebug.addTag(it.key to (value?.toString() ?: UNDEFINED_VALUE))
                    }
                } else {
                    userPropertiesTrace[it.key] = value?.toString()
                        ?: UNDEFINED_VALUE
                    userDebug.addTag("trace ${it.key}" to (value?.toString() ?: UNDEFINED_VALUE))
                }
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
        sendDmpTag(eventType = eventTag.value.name, bundle = bundle)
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
        sendDmpTag(eComTag.name, eComTag.eComBundle)
    }

    fun sendPurchaseTag(orderBundle: Bundle, name: String) {
        purchaseDebug.addTag(name to orderBundle)
        if (DidomiFeatureFlipping.googleAnalyticsEnabled) {
            fireBaseAnalytics.logEvent(name, orderBundle)
        } else {
            queueTag.add(EventTrace(name, orderBundle))
        }
        sendDmpTag(name, orderBundle)
    }

    val queueTag = mutableListOf<EventTrace>()
    val dmpTagQueue = mutableListOf<EventTrace>()
    var userPropertiesTrace: MutableMap<String, String> = mutableMapOf()
}

data class EventTrace(val name: String, val bundle: Bundle)
