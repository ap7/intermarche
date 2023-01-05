package com.intermarche.moninter.tools

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.featureflipping.DidomiFeatureFlipping
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.didomi.sdk.Didomi
import io.didomi.sdk.DidomiInitializeParameters
import io.didomi.sdk.events.ConsentChangedEvent
import io.didomi.sdk.events.EventListener
import timber.log.Timber

class ConsentManager(private val application: Application) : DefaultLifecycleObserver {
    fun init() {
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    private val vendors = enumValues<Vendors>()
    private val purposes = enumValues<Purposes>()

    override fun onCreate(owner: LifecycleOwner) {
        super.onCreate(owner)
        if (FeatureFlippingConfig.isDidomiEnabled() && !Didomi.getInstance().isInitialized) {
            val didomi = Didomi.getInstance()
            kotlin.runCatching {
                val didomiParams = DidomiInitializeParameters(
                    apiKey = BuildConfig.Didomi_KEY,
                    disableDidomiRemoteConfig = false
                )
                didomi.initialize(
                    application = application,
                    parameters = didomiParams
                )
                didomi.onReady {
                    if (didomi.shouldConsentBeCollected()) {
                        addDidomiConsentListener()
                    }
                    loadVendorsAndPurposes()
                }
            }.onFailure {
                Timber.e("Error while initializing the Didomi SDK ${it.message}")
                enableVendorsInCaseDidomiOff()
            }
        } else {
            enableVendorsInCaseDidomiOff()
        }
    }

    private fun enableVendorsInCaseDidomiOff() {
        DidomiFeatureFlipping.adjustEnabled = true
        DidomiFeatureFlipping.luckyCartEnabled = true
    }

    private fun checkDidomiConsentAndInit(
        idDidomi: String,
        isForPurpose: Boolean = false,
        initConsent: () -> Unit
    ) {
        val didomi = Didomi.getInstance()
        val status: Boolean = if (isForPurpose) {
            didomi.userStatus.purposes.consent.enabled.any { it == idDidomi }
        } else {
            didomi.userStatus.vendors.globalConsent.enabled.any { it == idDidomi }
        }
        if (status) {
            initConsent.invoke()
        }
    }

    private fun addDidomiConsentListener() {
        val didomi = Didomi.getInstance()
        val singleChangeListener = object : EventListener() {
            override fun consentChanged(event: ConsentChangedEvent) {
                super.consentChanged(event)
                loadVendorsAndPurposes()
                didomi.removeEventListener(this)
            }
        }
        didomi.addEventListener(singleChangeListener)
    }

    private fun loadVendorsAndPurposes() {
        vendors.forEach {
            when (it) {
                Vendors.Lucky_cart -> {
                    checkDidomiConsentAndInit(it.idDidomi) {
                        DidomiFeatureFlipping.luckyCartEnabled = true
                    }
                }
                Vendors.GoogleAnalytics -> {
                    checkDidomiConsentAndInit(it.idDidomi) {
                        DidomiFeatureFlipping.googleAnalyticsEnabled = true
                    }
                }
                Vendors.FaceBook -> {
                    checkDidomiConsentAndInit(it.idDidomi) {
                    }
                }
                Vendors.Content_Square -> {
                    checkDidomiConsentAndInit(it.idDidomi) {
                        DidomiFeatureFlipping.contentSquareEnabled = true
                    }
                }
                Vendors.Capital_Data -> {
                    checkDidomiConsentAndInit(it.idDidomi) {
                    }
                }
                Vendors.AB_Tasty -> {
                    checkDidomiConsentAndInit(it.idDidomi) {
                    }
                }
                Vendors.Adjust -> {
                    checkDidomiConsentAndInit(it.idDidomi) {
                        DidomiFeatureFlipping.adjustEnabled = true
                    }
                }
                Vendors.Google -> {
                }
                Vendors.DMP -> {
                    checkDidomiConsentAndInit(it.idDidomi) {
                        DidomiFeatureFlipping.dmpEnabled = true
                    }
                }
            }
        }
        purposes.forEach {
            when (it) {
                Purposes.CONTENT_PERSONALIZED -> {
                    checkDidomiConsentAndInit(it.idDidomi, isForPurpose = true) {
                        DidomiFeatureFlipping.contentPersonalizedEnabled = true
                    }
                }
            }
        }
    }
}

enum class Vendors(val idDidomi: String) {
    Lucky_cart("c:luckycart-LJbPFrSj"),
    Google("google"),
    GoogleAnalytics("c:googleana-rJxzcc63"),
    FaceBook("facebook"),
    Content_Square("c:contentsquare"),
    Capital_Data("c:capitalda-pHwaTZQJ"),
    AB_Tasty("c:abtasty-iGwQfEXM"),
    Adjust("c:adjustad4-B7mnaLDj"),
    DMP("284")
}

enum class Purposes(val idDidomi: String) {
    CONTENT_PERSONALIZED("select_personalized_content")
}
