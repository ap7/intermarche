package com.intermarche.moninter.tools

import io.didomi.sdk.events.ConsentChangedEvent
import io.didomi.sdk.events.EventListener
import io.didomi.sdk.events.HideNoticeEvent

class UserConsentEventListener(private val onUserConsentChanged: () -> Unit) :
    EventListener() {
    private var hasUserConsentChanged: Boolean = false

    override fun consentChanged(event: ConsentChangedEvent) {
        hasUserConsentChanged = true
    }

    override fun hideNotice(event: HideNoticeEvent) {
        if (hasUserConsentChanged) {
            onUserConsentChanged()
            hasUserConsentChanged = false
        }
    }
}
