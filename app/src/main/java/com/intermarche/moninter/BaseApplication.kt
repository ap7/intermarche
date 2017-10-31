package com.intermarche.moninter

import android.app.Application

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


    protected fun addModules(builder: DaggerAppComponent.Builder): DaggerAppComponent.Builder {
        return builder.appModule(AppModule(this))
                .networkModule(NetworkModule())
    }

}