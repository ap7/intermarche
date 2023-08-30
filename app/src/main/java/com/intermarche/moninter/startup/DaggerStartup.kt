package com.intermarche.moninter.startup

import android.app.Application
import android.content.Context
import androidx.startup.Initializer
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.core.analytics.di.AnalyticsModule
import com.intermarche.moninter.di.AppModule
import com.intermarche.moninter.di.CoroutineDispatcherModule
import com.intermarche.moninter.di.DaggerAppComponent
import com.intermarche.moninter.di.DaggerComponentInjector
import com.intermarche.moninter.di.DataModule
import com.intermarche.moninter.di.DomainModule
import com.intermarche.moninter.di.NetworkModule
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FEATURE_FLIPPING_KEY
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.tools.environmentswitch.LocalEnvironmentSwitch
import com.jakewharton.threetenabp.AndroidThreeTen
import io.reactivex.android.schedulers.AndroidSchedulers
import timber.log.Timber

class DaggerStartup : Initializer<Unit> {
    override fun create(context: Context) {
        AndroidThreeTen.init(context)
        if (BuildConfig.DEBUG) Timber.plant(Timber.DebugTree())
        ItmSchedulers.init(mainThread = AndroidSchedulers.mainThread())
        LocalEnvironmentSwitch.init(context.applicationContext)
        FeatureFlippingLocal.init(
            context.getSharedPreferences(
                FEATURE_FLIPPING_KEY,
                Context.MODE_PRIVATE,
            ),
        )
        val appComponent = DaggerAppComponent.builder()
            .appModule(AppModule(context.applicationContext as Application))
            .analyticsModule(AnalyticsModule())
            .networkModule(NetworkModule()).dataModule(DataModule()).domainModule(DomainModule())
            .coroutineDispatcherModule(
                CoroutineDispatcherModule(),
            ).build()
        DaggerComponentInjector.setAppComponent(appComponent)
    }

    override fun dependencies(): MutableList<Class<out Initializer<*>>> {
        return mutableListOf()
    }
}
