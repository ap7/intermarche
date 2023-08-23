package com.intermarche.moninter.tools.analytics.partner

import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.domain.tools.analytics.partner.OriginType
import com.intermarche.moninter.domain.tools.analytics.partner.PartnerTrackingContextCollector
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.consent.Purposes
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.annotations.VisibleForTesting
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class PepsPartnerTrackingContextCollector(
    consentManager: ConsentManager,
    backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    coroutineScope: CoroutineScope = ProcessLifecycleOwner.get().lifecycleScope,
    private val uuidProvider: () -> UUID = { UUID.randomUUID() },
) : PartnerTrackingContextCollector {

    companion object {
        @VisibleForTesting
        internal const val LAST_PAGE_KEY = "x-itm-tracking-last-page-id"

        @VisibleForTesting
        internal const val PAGE_KEY = "x-itm-tracking-page-id"

        @VisibleForTesting
        internal const val ORIGIN_TYPE_KEY = "x-itm-tracking-origin-type"

        @VisibleForTesting
        internal const val PRODUCT_SW_KEY = "x-itm-tracking-product-sw"
    }

    private val trackingContext = ConcurrentHashMap<String, String>()
    private var hasUserConsent = false

    init {
        PartnerTrackingContextCollector.defaultTrackingProvider = this
        coroutineScope.launch(backgroundDispatcher) {
            consentManager.observePurpose(Purposes.CREATE_CONTENT_PROFILE).onEach {
                hasUserConsent = it
            }.launchIn(coroutineScope)
        }
    }

    override fun generateTrackingData(originType: OriginType?, sponsorShipTag: String?) {
        if (hasUserConsent) {
            trackingContext[PAGE_KEY].safeUpdateContextValue(LAST_PAGE_KEY)
            originType?.key.safeUpdateContextValue(ORIGIN_TYPE_KEY)
            sponsorShipTag?.safeUpdateContextValue(PRODUCT_SW_KEY)
            trackingContext[PAGE_KEY] = uuidProvider().toString()
        }
    }

    override fun retrieveTrackingValues(): Map<String, String> =
        if (hasUserConsent && trackingContext.containsKey(PAGE_KEY)) {
            trackingContext
        } else {
            emptyMap()
        }

    override fun recycle() {
        val lastPage = trackingContext[PAGE_KEY]
        trackingContext.clear()
        if (hasUserConsent) {
            lastPage.safeUpdateContextValue(LAST_PAGE_KEY)
        }
    }

    private fun String?.safeUpdateContextValue(key: String) {
        this.takeUnless { it.isNullOrBlank() }?.let {
            trackingContext[key] = it
        }
    }
}
