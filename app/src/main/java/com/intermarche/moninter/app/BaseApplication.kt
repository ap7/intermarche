package com.intermarche.moninter.app

import android.app.Application
import com.intermarche.moninter.di.AppComponent
import com.intermarche.moninter.di.AppModule
import com.intermarche.moninter.di.DaggerAppComponent
import com.intermarche.moninter.di.NetworkModule
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.android.schedulers.AndroidSchedulers

open class BaseApplication : Application() {


    lateinit var component: AppComponent
        private set

    override fun onCreate() {
        super.onCreate()
        ItmSchedulers.init(mainThread = AndroidSchedulers.mainThread())
        initializeComponent()
    }

    private fun initializeComponent() {
        component = addModules(DaggerAppComponent.builder()).build()
    }


    protected fun addModules(builder: DaggerAppComponent.Builder): DaggerAppComponent.Builder {
        return builder.appModule(AppModule(this))
                .networkModule(NetworkModule())
    }

}
