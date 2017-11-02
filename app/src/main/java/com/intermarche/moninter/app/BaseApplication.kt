package com.intermarche.moninter.app

import android.app.Application
import com.intermarche.moninter.di.AppComponent
import com.intermarche.moninter.di.AppModule
import com.intermarche.moninter.di.DaggerAppComponent
import com.intermarche.moninter.di.DaggerAppComponent.Builder
import com.intermarche.moninter.di.NetworkModule

open class BaseApplication : Application() {


    lateinit var component: AppComponent
        private set

    override fun onCreate() {
        super.onCreate()
        initializeComponent()
    }

    private fun initializeComponent() {
        component = addModules(DaggerAppComponent.builder()).build()
    }


    protected fun addModules(builder: Builder): Builder {
        return builder.appModule(AppModule(this))
                .networkModule(NetworkModule())
    }

}