package com.intermarche.moninter.statup

import android.content.Context
import androidx.startup.Initializer
import com.intermarche.moninter.app.data.SmartConsoRefreshStrategy
import com.intermarche.moninter.di.DaggerComponentInjector
import javax.inject.Inject

class SmartConsoRefreshStrategyInitializer : Initializer<SmartConsoRefreshStrategy> {
    @Inject
    lateinit var smartConsoRefreshStrategy: SmartConsoRefreshStrategy
    override fun dependencies(): MutableList<Class<out Initializer<*>>> {
        return mutableListOf(DaggerStartup::class.java)
    }

    override fun create(context: Context): SmartConsoRefreshStrategy {
        DaggerComponentInjector.appComponent().inject(this)
        return smartConsoRefreshStrategy
    }
}
