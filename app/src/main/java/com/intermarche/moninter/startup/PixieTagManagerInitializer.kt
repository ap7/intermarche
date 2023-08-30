package com.intermarche.moninter.startup

import android.content.Context
import androidx.startup.Initializer
import com.intermarche.moninter.core.analytics.trackers.pixie.PixieTagManager
import com.intermarche.moninter.di.DaggerComponentInjector
import javax.inject.Inject

class PixieTagManagerInitializer : Initializer<PixieTagManager> {
    @Inject
    lateinit var pixieTagManager: PixieTagManager
    override fun create(context: Context): PixieTagManager {
        DaggerComponentInjector.appComponent().inject(this)
        return pixieTagManager
    }

    override fun dependencies(): MutableList<Class<out Initializer<*>>> {
        return mutableListOf(DaggerStartup::class.java)
    }
}
