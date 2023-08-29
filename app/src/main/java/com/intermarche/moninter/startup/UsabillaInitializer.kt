package com.intermarche.moninter.startup

import android.content.Context
import androidx.startup.Initializer
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.usabilla.sdk.ubform.Usabilla
import com.usabilla.sdk.ubform.UsabillaReadyCallback
import timber.log.Timber

class UsabillaInitializer : Initializer<StartAppWorker> {
    override fun create(context: Context): StartAppWorker {
        return object : StartAppWorker() {
            override fun startupWork() {
                if (FeatureFlippingConfig.isUsabillaIdEnabled()) {
                    Usabilla.initialize(
                        context,
                        BuildConfig.USABILLA_APP_ID,
                        null,
                        object : UsabillaReadyCallback {
                            override fun onUsabillaInitialized() {
                                Timber.i("Usabilla initialized")
                                (context.applicationContext as? MonInterApplication)?.isUsabillaInitialized =
                                    true
                            }
                        },
                    )
                    Usabilla.debugEnabled = BuildConfig.DEBUG
                }
            }

            override fun clear() {
                // NOTHING TO DO
            }
        }
    }

    override fun dependencies(): MutableList<Class<out Initializer<*>>> {
        return mutableListOf()
    }
}
