package com.intermarche.moninter

import com.crashlytics.android.Crashlytics
import com.crashlytics.android.core.CrashlyticsCore
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.utils.unsafeLazy
import com.jakewharton.threetenabp.AndroidThreeTen
import io.fabric.sdk.android.Fabric
import timber.log.Timber
import timber.log.Timber.DebugTree
import kotlin.LazyThreadSafetyMode.NONE

class MonInterApplication : BuildTypeApplication() {

    val injector by unsafeLazy { DaggerComponentInjector(this) }

    override fun onCreate() {
        super.onCreate()
        Fabric.with(this,
                    Crashlytics.Builder().core(CrashlyticsCore.Builder().disabled(BuildConfig.DEBUG).build()).build())
        AndroidThreeTen.init(this)
        ItmSchedulers.init()
        if (BuildConfig.DEBUG) Timber.plant(DebugTree())
    }
}
