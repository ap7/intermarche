package com.intermarche.moninter.statup

import android.content.Context
import androidx.startup.Initializer
import com.intermarche.moninter.di.DaggerComponentInjector
import com.intermarche.moninter.domain.UniqueIdGenerator
import javax.inject.Inject
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class UniqueIdGeneratorStartup : Initializer<Unit> {
    @Inject
    lateinit var uniqueIdGenerator: UniqueIdGenerator
    override fun create(context: Context) {
        DaggerComponentInjector.appComponent().inject(this)
        GlobalScope.launch {
            uniqueIdGenerator.setup()
        }
    }

    override fun dependencies(): MutableList<Class<out Initializer<*>>> {
        return mutableListOf(DaggerStartup::class.java)
    }
}
