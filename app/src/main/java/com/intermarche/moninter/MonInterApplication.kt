package com.intermarche.moninter

import android.app.Activity
import com.crashlytics.android.Crashlytics
import com.crashlytics.android.core.CrashlyticsCore
import com.intermarche.moninter.rx.ItmSchedulers
import io.fabric.sdk.android.Fabric
import kotlin.LazyThreadSafetyMode.NONE

class MonInterApplication : BaseApplication() {

    val injector by lazy(NONE) { DaggerComponentInjector(this) }

    override fun onCreate() {
        super.onCreate()
        ItmSchedulers.init()
        Fabric.with(this,
                    Crashlytics.Builder().core(CrashlyticsCore.Builder().disabled(BuildConfig.DEBUG).build()).build())

    }
}

val Activity.injector
    get() = (application as MonInterApplication).injector