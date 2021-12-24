package com.intermarche.moninter.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.android.schedulers.AndroidSchedulers
import timber.log.Timber
import timber.log.Timber.DebugTree

class TestApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        ItmSchedulers.init(mainThread = AndroidSchedulers.mainThread())
        Timber.plant(DebugTree())
        MonInterApplication.resources =
            ApplicationProvider.getApplicationContext<Application>().resources
    }
}
