package com.intermarche.moninter.core.analytics.trackers.adjust

import android.content.Context
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.adjust.sdk.Adjust
import com.adjust.sdk.AdjustConfig
import com.adjust.sdk.AdjustEvent
import com.intermarche.moninter.core.analytics.BuildConfig
import com.intermarche.moninter.core.analytics.TagDebug
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.consent.Vendors
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Collections

@Suppress("TooManyFunctions")
class AdjustTagManager(
    val onlinePreferences: OnlinePreferences,
    val isDebugMode: Boolean,
    private val context: Context,
    private val consentManager: ConsentManager,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : DefaultLifecycleObserver {
    companion object {
        const val USER_ID_KEY = "user_id"

        private const val ADJUST_PARTNER_PARAM_PRODUCT_ID = "ProductID"
        private const val ADJUST_PARTNER_PARAM_TRANSACTION_ID = "TransactionID"
        private const val ADJUST_PARTNER_PARAM_CONVERSION_VALUE = "ConversionValue"
        private const val ADJUST_PARTNER_PARAM_PRODUCTS_IDS = "ProductsIds"

        private const val ADJUST_PROSPECTUS_EVENT_DEBUG = "hpt7ke"
        private const val ADJUST_FID_CREATION_EVENT_DEBUG = "966ylg"
        private const val ADJUST_FID_LINKING_EVENT_DEBUG = "8ysnua"
        private const val ADJUST_FIRST_ORDER_EVENT_DEBUG = "q1v5tq"
        private const val ADJUST_ORDER_RECAP_EVENT_DEBUG = "bj8gxy"
        private const val ADJUST_REVENUE_EVENT_DEBUG = "dicgac"
        private const val ADJUST_SIGN_UP_EVENT_DEBUG = "esf1ij"
        private const val ADJUST_SIGN_IN_EVENT_DEBUG = "75cbjq"
        private const val ADJUST_ADD_TO_CART_EVENT_DEBUG = "mqtddc"
        private const val ADJUST_ADD_TO_MKP_CART_EVENT_DEBUG = "riv1qd"
        private const val ADJUST_ORDER_RECAP_MKP_EVENT_DEBUG = "xgi0qz"

        private const val ADJUST_PROSPECTUS_EVENT_RELEASE = "z8g9jr"
        private const val ADJUST_FID_CREATION_EVENT_RELEASE = "d74idn"
        private const val ADJUST_FID_LINKING_EVENT_RELEASE = "f7d5c6"
        private const val ADJUST_FIRST_ORDER_EVENT_RELEASE = "nfp9z3"
        private const val ADJUST_ORDER_RECAP_EVENT_RELEASE = "op9k3a"
        private const val ADJUST_REVENUE_EVENT_RELEASE = "n8xs0u"
        private const val ADJUST_SIGN_UP_EVENT_RELEASE = "dyb474"
        private const val ADJUST_SIGN_IN_EVENT_RELEASE = "rrifgb"
        private const val ADJUST_ADD_TO_CART_EVENT_RELEASE = "coad3r"
        private const val ADJUST_ADD_TO_MKP_CART_EVENT_RELEASE = "reldao"
        private const val ADJUST_ORDER_RECAP_MKP_EVENT_RELEASE = "ai29er"
    }

    fun getDebugger() = tagDebug

    private val queueEvents = Collections.synchronizedList(mutableListOf<AdjustEvent>())

    var adjustProspectusTagAlreadySent = false

    var adjustInitialized: Boolean = false

    private suspend fun initAdjust() {
        // for Didomi
        if (adjustInitialized) {
            return
        }
        val appToken = BuildConfig.ADJUST_TOKEN
        val environment =
            if (BuildConfig.ADJUST_PRODUCTION_ENABLED) {
                AdjustConfig.ENVIRONMENT_PRODUCTION
            } else {
                AdjustConfig.ENVIRONMENT_SANDBOX
            }
        val config = AdjustConfig(context, appToken, environment)
        config.setOnAttributionChangedListener { attribution ->

            // Get Adjust properties
            val adjustData = JSONObject()
            adjustData.put("network", attribution.network)
            adjustData.put("campaign", attribution.campaign)
            adjustData.put("adGroup", attribution.adgroup)
            adjustData.put("creative", attribution.creative)
        }

        Adjust.onCreate(config)
        withContext(Dispatchers.Main) {
            ProcessLifecycleOwner.get().lifecycle.addObserver(this@AdjustTagManager)
        }
        adjustInitialized = true
    }

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        if (adjustInitialized) {
            Adjust.onResume()
        }
    }

    override fun onPause(owner: LifecycleOwner) {
        super.onPause(owner)
        if (adjustInitialized) {
            Adjust.onPause()
        }
    }

    private val tagDebug = object : TagDebug<Pair<String, List<String>>>() {
        override val debugger = "ADJUST"
        override fun Pair<String, List<String>>.format(): Pair<String, List<String>> = this
    }

    fun orderRecap(amount: Double, orderId: String, productIds: List<String>) {
        trackEvent(
            "Order",
            if (isDebugMode) ADJUST_ORDER_RECAP_EVENT_DEBUG else ADJUST_ORDER_RECAP_EVENT_RELEASE,
            mapOf(
                ADJUST_PARTNER_PARAM_TRANSACTION_ID to orderId,
                ADJUST_PARTNER_PARAM_CONVERSION_VALUE to amount.toString(),
                ADJUST_PARTNER_PARAM_PRODUCTS_IDS to productIds.joinToString(","),
            ),
        )

        val eventToken =
            if (isDebugMode) ADJUST_REVENUE_EVENT_DEBUG else ADJUST_REVENUE_EVENT_RELEASE
        val revenueEvent = AdjustEvent(eventToken)
        revenueEvent.setRevenue(amount, "EUR")
        revenueEvent.setOrderId(orderId)
        trackEvent(revenueEvent)
        tagDebug.addTag(
            "REVENUE_EVENT" to listOf(
                "Event token: $eventToken",
                "Amount: $amount EUR",
                "Order Id: $orderId",
            ),
        )
    }

    fun signUpSuccess() {
        trackEvent(
            "Sign up",
            if (isDebugMode) ADJUST_SIGN_UP_EVENT_DEBUG else ADJUST_SIGN_UP_EVENT_RELEASE,
        )
    }

    fun signInSuccess() {
        trackEvent(
            "Sign in",
            if (isDebugMode) ADJUST_SIGN_IN_EVENT_DEBUG else ADJUST_SIGN_IN_EVENT_RELEASE,
        )
    }

    fun addToCart(productId: String) {
        trackEvent(
            "Add to cart",
            if (isDebugMode) ADJUST_ADD_TO_CART_EVENT_DEBUG else ADJUST_ADD_TO_CART_EVENT_RELEASE,
            mapOf(ADJUST_PARTNER_PARAM_PRODUCT_ID to productId),
        )
    }

    fun addToMKPCart() {
        trackEvent(
            "Add to MKP cart",
            if (isDebugMode) {
                ADJUST_ADD_TO_MKP_CART_EVENT_DEBUG
            } else {
                ADJUST_ADD_TO_MKP_CART_EVENT_RELEASE
            },
        )
    }

    fun onMKPRecap() {
        trackEvent(
            "MKP Recap",
            if (isDebugMode) {
                ADJUST_ORDER_RECAP_MKP_EVENT_DEBUG
            } else {
                ADJUST_ORDER_RECAP_MKP_EVENT_RELEASE
            },
        )
    }

    fun adjustProspectusTag() {
        if (adjustProspectusTagAlreadySent) {
            return
        }
        adjustProspectusTagAlreadySent = true
        trackEvent(
            "Prospectus",
            if (isDebugMode) ADJUST_PROSPECTUS_EVENT_DEBUG else ADJUST_PROSPECTUS_EVENT_RELEASE,
        )
    }

    fun adjustFidCreationTag() {
        trackEvent(
            "Fid creation",
            if (isDebugMode) {
                ADJUST_FID_CREATION_EVENT_DEBUG
            } else {
                ADJUST_FID_CREATION_EVENT_RELEASE
            },
        )
    }

    fun adjustFidLinkingTag() {
        trackEvent(
            "Fid linking",
            if (isDebugMode) ADJUST_FID_LINKING_EVENT_DEBUG else ADJUST_FID_LINKING_EVENT_RELEASE,
        )
    }

    fun adjustFirstOrderTag() {
        trackEvent(
            "First order",
            if (isDebugMode) {
                ADJUST_FIRST_ORDER_EVENT_DEBUG
            } else {
                ADJUST_FIRST_ORDER_EVENT_RELEASE
            },
        )
    }

    init {
        ProcessLifecycleOwner.get().lifecycleScope.launch(backgroundDispatcher) {
            consentManager.observeVendor(Vendors.ADJUST)
                .collectLatest {
                    if (it) {
                        initAdjust()
                        queueEvents.forEach {
                            Adjust.trackEvent(it)
                        }
                        queueEvents.clear()
                    }
                }
        }
    }

    private fun trackEvent(
        eventName: String,
        eventToken: String,
        partnerParameters: Map<String, String>? = null,
    ) {
        ProcessLifecycleOwner.get().lifecycleScope.launch(backgroundDispatcher) {
            tagDebug.addTag(
                eventName to listOf(
                    "Event Token: $eventToken",
                    "Partner Parameters : ${partnerParameters?.toString()}",
                ),
            )
            trackEvent(
                AdjustEvent(eventToken).apply {
                    partnerParameters?.let {
                        addPartnerParameters(it)
                    }
                },
            )
        }
    }

    private fun AdjustEvent.addPartnerParameters(partnerParameters: Map<String, String>) {
        partnerParameters.forEach { (parameterKey, parameterValue) ->
            if (parameterValue.isNotEmpty()) addPartnerParameter(parameterKey, parameterValue)
        }
    }

    private fun trackEvent(event: AdjustEvent) {
        ProcessLifecycleOwner.get().lifecycleScope.launch(backgroundDispatcher) {
            onlinePreferences.getAuthProfile()?.accountId?.let {
                event.addCallbackParameter(USER_ID_KEY, it)
            }
            if (consentManager.checkVendor(Vendors.ADJUST)) {
                Adjust.trackEvent(event)
            } else {
                queueEvents.add(event)
            }
        }
    }
}
