package com.intermarche.moninter.startup

import android.content.Context
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.startup.Initializer
import com.intermarche.moninter.di.DaggerComponentInjector
import com.intermarche.moninter.domain.UniqueIdGenerator
import kotlinx.coroutines.launch
import javax.inject.Inject

class UniqueIdGeneratorInitializer : Initializer<Unit> {
    @Inject
    lateinit var uniqueIdGenerator: UniqueIdGenerator
    override fun create(context: Context) {
        DaggerComponentInjector.appComponent().inject(this)
        ProcessLifecycleOwner.get().lifecycleScope.launch {
            uniqueIdGenerator.setup()
        }
    }

    override fun dependencies(): MutableList<Class<out Initializer<*>>> {
        return mutableListOf(DaggerStartup::class.java)
    }
}
