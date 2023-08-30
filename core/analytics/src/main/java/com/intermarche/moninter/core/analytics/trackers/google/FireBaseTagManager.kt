package com.intermarche.moninter.core.analytics.trackers.google

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.preference.PreferenceManager
import com.google.firebase.analytics.FirebaseAnalytics
import com.intermarche.moninter.core.analytics.TagDebug
import com.intermarche.moninter.core.analytics.USER_ID_KEY
import com.intermarche.moninter.core.analytics.USER_ID_RCU_SHA256
import com.intermarche.moninter.core.analytics.USER_ID_SHA256_KEY
import com.intermarche.moninter.core.analytics.pdm.EComTag
import com.intermarche.moninter.core.analytics.pdm.EventTag
import com.intermarche.moninter.core.analytics.pdm.OrderPurchaseTag
import com.intermarche.moninter.core.analytics.pdm.ScreenTag
import com.intermarche.moninter.core.analytics.pdm.TAG
import com.intermarche.moninter.domain.dmp.DmpTagUseCase
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.consent.Vendors
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.Collections

const val CONSENT_KEY = "IABTCF_TCString"

class FireBaseTagManager(
    private val dmpTagUseCase: DmpTagUseCase,
    private val consentManager: ConsentManager,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val context: Context,
) {
    companion object {
        const val UNDEFINED_VALUE = "undefined"
    }
    private val fireBaseAnalytics = FirebaseAnalytics.getInstance(context)

    private val consentValue =
        PreferenceManager.getDefaultSharedPreferences(context).getString(CONSENT_KEY, null)

    private var userProperties: Map<String, Any?> = mapOf()

    private val queueTag = Collections.synchronizedList(mutableListOf<TAG>())
    private val dmpTagQueue = Collections.synchronizedList(mutableListOf<TAG>())
    private var userPropertiesTrace: MutableMap<String, String> =
        Collections.synchronizedMap(mutableMapOf())

    private val screenDebug = object : TagDebug<Pair<String, Bundle>>() {
        override val debugger: String = "screen"
        override fun Pair<String, Bundle>.format(): Pair<String, List<String>> {
            return first to second.keySet().map {
                "$it\n${second.getString(it)} \n"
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
                "$it\n${second.getString(it)} \n"
            }
        }
    }

    private val purchaseDebug = object : TagDebug<Pair<String, Bundle>>() {
        override val debugger: String = "purchase"
        override fun Pair<String, Bundle>.format(): Pair<String, List<String>> {
            return first to second.keySet().map {
                "$it\n${second.getString(it)} \n"
            }
        }
    }

    private val ecomDebug = object : TagDebug<Pair<String, Bundle>>() {
        override val debugger: String = "ecom"
        override fun Pair<String, Bundle>.format(): Pair<String, List<String>> {
            return first to second.keySet().map {
                "$it\n${second.getString(it)} \n"
            }
        }
    }

    init {
        fireBaseAnalytics.setAnalyticsCollectionEnabled(false)
        ProcessLifecycleOwner.get().lifecycleScope.launch(backgroundDispatcher) {
            ProcessLifecycleOwner.get().repeatOnLifecycle(Lifecycle.State.CREATED) {
                consentManager.observeVendor(Vendors.GOOGLE_ANALYTICS).collectLatest {
                    Timber.e("FireBaseTagManager change $it")
                    fireBaseAnalytics.setAnalyticsCollectionEnabled(it)
                    if (it) {
                        Timber.e("FireBaseTagManager change enable")
                        if (queueTag.isNotEmpty()) {
                            queueTag.forEach { eventTrace ->
                                fireBaseAnalytics.logEvent(eventTrace.type, eventTrace.bundle)
                                sendDmpTag(eventTrace)
                            }
                            queueTag.clear()
                        }
                        userPropertiesTrace.forEach { entry ->
                            fireBaseAnalytics.setUserProperty(entry.key, entry.value)
                        }
                        userPropertiesTrace = mutableMapOf()
                    }
                }

                consentManager.observeVendor(Vendors.DMP).collectLatest { consentValue ->
                    if (consentValue) {
                        dmpTagQueue.onEach {
                            sendDmpTag(it)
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

    internal fun sendTag(tag: TAG) {
        when (tag) {
            is EComTag -> ecomDebug.addTag(tag.debugName to tag.bundle)
            is EventTag -> interactionDebug.addTag(tag.debugName to tag.bundle)
            is OrderPurchaseTag -> purchaseDebug.addTag(tag.debugName to tag.bundle)
            is ScreenTag -> screenDebug.addTag(tag.debugName to tag.bundle)
        }
        if (consentManager.checkVendor(Vendors.GOOGLE_ANALYTICS)) {
            fireBaseAnalytics.logEvent(tag.type, tag.bundle)
        } else {
            queueTag.add(tag)
        }
    }

    @SuppressLint("CheckResult")
    private fun sendDmpTag(tag: TAG) {
        if (FeatureFlippingConfig.isWeboramaEnabled()) {
            if (consentManager.checkVendor(Vendors.DMP)) {
                synchronized(userProperties) {
                    dmpTagUseCase.sendTag(
                        consentValue,
                        consentManager.isConsentRequired(),
                        tag.bundle,
                        userIdRcuSha256 = userProperties[USER_ID_RCU_SHA256] as? String,
                        userIdSha256 = userProperties[USER_ID_SHA256_KEY] as? String,
                        eventType = tag.type,
                    )
                        .subscribe({
                        }, {
                            Timber.e(it.toString())
                        })
                }
            } else {
                dmpTagQueue.add(tag)
            }
        }
    }

    fun sendUserPropriety(newUserProperties: MutableMap<String, Any?>) {
        val isGoogleAnalyticsEnabled = consentManager.checkVendor(Vendors.GOOGLE_ANALYTICS)
        synchronized(newUserProperties) {
            userProperties = newUserProperties
            newUserProperties.forEach {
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
                                ?: UNDEFINED_VALUE,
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

    fun sendEventName(eventName: String) {
        interactionDebug.addTag(eventName to Bundle())
        if (consentManager.checkVendor(Vendors.GOOGLE_ANALYTICS)) {
            fireBaseAnalytics.logEvent(eventName, null)
        }
    }
}

data class EventTrace(val name: String, val bundle: Bundle)
