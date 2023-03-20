package com.intermarche.moninter.analytics.trackers.google

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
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
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.consent.Vendors
import io.didomi.sdk.Didomi
import java.util.Collections
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber

class FireBaseTagManager(
    private val fireBaseAnalytics: FirebaseAnalytics,
    private val dmpTagUseCase: DmpTagUseCase,
    private val consentManager: ConsentManager,
    context: Context
) {
    companion object {
        const val UNDEFINED_VALUE = "undefined"
    }

    private val consentValue =
        PreferenceManager.getDefaultSharedPreferences(context).getString(CONSENT_KEY, null)
    private var userProperties = Collections.synchronizedMap(mutableMapOf<String, Any?>())

    private val queueTag = Collections.synchronizedList(mutableListOf<EventTrace>())
    private val dmpTagQueue = Collections.synchronizedList(mutableListOf<EventTrace>())
    var userPropertiesTrace: MutableMap<String, String> =
        Collections.synchronizedMap(mutableMapOf())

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
        ProcessLifecycleOwner.get().lifecycleScope.launch(Dispatchers.IO) {
            ProcessLifecycleOwner.get().repeatOnLifecycle(Lifecycle.State.CREATED) {
                consentManager.observeVendor(Vendors.GoogleAnalytics).collectLatest {
                    Timber.e("FireBaseTagManager change $it")
                    fireBaseAnalytics.setAnalyticsCollectionEnabled(it)
                    if (it) {
                        Timber.e("FireBaseTagManager change enable")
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

                consentManager.observeVendor(Vendors.DMP).collect {
                    if (it) {
                        dmpTagQueue.forEach {
                            sendDmpTag(it.name, it.bundle)
                        }
                        dmpTagQueue.clear()
                    }
                }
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

        if (consentManager.checkVendor(Vendors.GoogleAnalytics)) {
            Timber.e("FireBaseTagManager enable")
            fireBaseAnalytics.logEvent(screenTAG.value.name, bundle)
        } else {
            Timber.e("FireBaseTagManager disable")

            queueTag.add(EventTrace(screenTAG.value.name, bundle))
        }
        sendDmpTag(screenTAG.value.name, bundle)
    }

    @SuppressLint("CheckResult")
    fun sendDmpTag(eventType: String, bundle: Bundle) {
        if (FeatureFlippingConfig.isWeboramaEnabled()) {
            if (consentManager.checkVendor(Vendors.DMP)) {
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
        val isGoogleAnalyticsEnabled = consentManager.checkVendor(Vendors.GoogleAnalytics)
        synchronized(userProperties) {
            userProperties.clear()
            userProperties.putAll(newUserProperties)
            userProperties.forEach {
                val value = it.value
                if (isGoogleAnalyticsEnabled) {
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
        if (consentManager.checkVendor(Vendors.GoogleAnalytics)) {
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
        if (consentManager.checkVendor(Vendors.GoogleAnalytics)) {
            fireBaseAnalytics.logEvent(eComTag.name, eComTag.eComBundle)
        } else {
            queueTag.add(EventTrace(eComTag.name, eComTag.eComBundle))
        }
        sendDmpTag(eComTag.name, eComTag.eComBundle)
    }

    fun sendPurchaseTag(orderBundle: Bundle, name: String) {
        purchaseDebug.addTag(name to orderBundle)
        if (consentManager.checkVendor(Vendors.GoogleAnalytics)) {
            fireBaseAnalytics.logEvent(name, orderBundle)
        } else {
            queueTag.add(EventTrace(name, orderBundle))
        }
        sendDmpTag(name, orderBundle)
    }
}

data class EventTrace(val name: String, val bundle: Bundle)
