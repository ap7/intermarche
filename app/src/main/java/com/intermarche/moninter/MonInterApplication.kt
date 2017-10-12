package com.intermarche.moninter

import com.crashlytics.android.Crashlytics
import com.crashlytics.android.core.CrashlyticsCore
import com.intermarche.moninter.data.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.rx.ItmSchedulers
import com.jakewharton.threetenabp.AndroidThreeTen
import io.fabric.sdk.android.Fabric
import timber.log.Timber
import timber.log.Timber.DebugTree
import kotlin.LazyThreadSafetyMode.NONE

class MonInterApplication : BaseApplication() {

    val injector by lazy(NONE) { DaggerComponentInjector(this) }

    override fun onCreate() {
        super.onCreate()
        ItmSchedulers.init()
        Fabric.with(this,
                    Crashlytics.Builder().core(CrashlyticsCore.Builder().disabled(BuildConfig.DEBUG).build()).build())
        AndroidThreeTen.init(this)
        if (BuildConfig.DEBUG) Timber.plant(DebugTree())

        LocalFeatureFlipping.init(this)
    }
}
