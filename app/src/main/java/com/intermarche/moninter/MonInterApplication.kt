package com.intermarche.moninter

import android.app.Application
import com.crashlytics.android.Crashlytics
import com.crashlytics.android.core.CrashlyticsCore
import com.intermarche.moninter.rx.ItmSchedulers
import io.fabric.sdk.android.Fabric

class MonInterApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ItmSchedulers.init()
        Fabric.with(this,
                    Crashlytics.Builder().core(CrashlyticsCore.Builder().disabled(BuildConfig.DEBUG).build()).build())
    }
}