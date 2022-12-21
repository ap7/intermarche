package com.intermarche.moninter.statup

import android.app.Application
import android.content.Context
import androidx.startup.Initializer
import com.intermarche.moninter.di.AppModule
import com.intermarche.moninter.di.CoroutineDispatcherModule
import com.intermarche.moninter.di.DaggerAppComponent
import com.intermarche.moninter.di.DaggerComponentInjector
import com.intermarche.moninter.di.DataModule
import com.intermarche.moninter.di.DomainModule
import com.intermarche.moninter.di.NetworkModule
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.environmentswitch.LocalEnvironmentSwitch
import io.reactivex.android.schedulers.AndroidSchedulers

class DaggerStartup : Initializer<Unit> {
    override fun create(context: Context) {
        ItmSchedulers.init(mainThread = AndroidSchedulers.mainThread())
        LocalEnvironmentSwitch.init(context.applicationContext)
        val appComponent = DaggerAppComponent.builder()
            .appModule(AppModule(context.applicationContext as Application))
            .networkModule(NetworkModule()).dataModule(DataModule()).domainModule(DomainModule())
            .coroutineDispatcherModule(
                CoroutineDispatcherModule()
            ).build()
        DaggerComponentInjector.setAppComponent(appComponent)
    }

    override fun dependencies(): MutableList<Class<out Initializer<*>>> {
        return mutableListOf()
    }
}
