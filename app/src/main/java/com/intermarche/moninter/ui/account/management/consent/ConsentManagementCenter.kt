package com.intermarche.moninter.ui.account.management.consent

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.displaySnackbar
import io.didomi.sdk.Didomi
import io.didomi.sdk.events.ConsentChangedEvent
import io.didomi.sdk.events.EventListener
import io.didomi.sdk.events.HideNoticeEvent

class ConsentManagementCenter(
    private val hostActivity: AppCompatActivity,
    private val didomi: Didomi = Didomi.getInstance()
) : DefaultLifecycleObserver {

    private val listener: UserConsentEventListener by lazy {
        UserConsentEventListener(onUserConsentChanged = ::handleUserChangeConsent)
    }

    init {
        hostActivity.lifecycle.addObserver(this)
    }

    fun showConsentManagementCenter() {
        didomi.takeIf { it.isReady }?.showPreferences(hostActivity)
    }


    private fun handleUserChangeConsent() {
        hostActivity.displaySnackbar(R.string.account_consent_update_infos_message)
    }

    override fun onStart(owner: LifecycleOwner) {
        didomi.addEventListener(listener)
    }

    override fun onStop(owner: LifecycleOwner) {
        didomi.removeEventListener(listener)
    }
}

private class UserConsentEventListener(private val onUserConsentChanged: () -> Unit) :
    EventListener() {
    private var hasUserConsentChanged: Boolean = false

    override fun consentChanged(event: ConsentChangedEvent?) {
        hasUserConsentChanged = true
    }

    override fun hideNotice(event: HideNoticeEvent?) {
        if (hasUserConsentChanged) {
            onUserConsentChanged()
            hasUserConsentChanged = false
        }
    }
}
