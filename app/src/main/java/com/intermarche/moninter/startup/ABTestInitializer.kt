package com.intermarche.moninter.startup

import android.content.Context
import androidx.startup.Initializer
import com.intermarche.moninter.di.DaggerComponentInjector
import com.intermarche.moninter.tools.ABTest
import javax.inject.Inject

class ABTestInitializer : Initializer<ABTest> {
    @Inject
    lateinit var abTest: ABTest
    override fun create(context: Context): ABTest {
        DaggerComponentInjector.appComponent().inject(this)
        return abTest
    }

    override fun dependencies(): MutableList<Class<out Initializer<*>>> {
        return mutableListOf(DaggerStartup::class.java)
    }
}
