package com.intermarche.moninter.startup

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.startup.Initializer
import com.adjust.sdk.Adjust
import com.batch.android.Batch
import com.intermarche.moninter.di.DaggerComponentInjector
import com.intermarche.moninter.tools.analytics.partner.PepsPartnerTrackingContextCollector
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.consent.Vendors
import timber.log.Timber
import javax.inject.Inject

class ConsentManagerInitializer : Initializer<Unit> {
    @Inject
    lateinit var consentManager: ConsentManager
    override fun create(context: Context) {
        DaggerComponentInjector.appComponent().inject(this)
        context.registerReceiver(
            ITMTokenReceiver(consentManager),
            IntentFilter(Batch.ACTION_REGISTRATION_IDENTIFIER_OBTAINED),
            Batch.getBroadcastPermissionName(context),
            null,
        )
        PepsPartnerTrackingContextCollector(consentManager = consentManager)
    }

    override fun dependencies(): MutableList<Class<out Initializer<*>>> {
        return mutableListOf(DaggerStartup::class.java)
    }
}

class ITMTokenReceiver(private val consentManager: ConsentManager) : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent != null) {
            val provider = intent.getStringExtra(Batch.EXTRA_REGISTRATION_PROVIDER_NAME)
            val identifier = intent.getStringExtra(Batch.EXTRA_REGISTRATION_IDENTIFIER)
            Timber.i("ITMTokenReceiver: Got registration (from provider $provider): $identifier")

            if (consentManager.checkVendor(Vendors.ADJUST)) {
                Adjust.setPushToken(identifier, context)
            }
        }
    }
}
