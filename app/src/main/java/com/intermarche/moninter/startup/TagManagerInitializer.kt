package com.intermarche.moninter.startup

import android.content.Context
import androidx.startup.Initializer
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.di.DaggerComponentInjector
import javax.inject.Inject

class TagManagerInitializer : Initializer<TagManager> {
    @Inject
    lateinit var tagManager: TagManager
    override fun create(context: Context): TagManager {
        DaggerComponentInjector.appComponent().inject(this)
        return tagManager
    }

    override fun dependencies(): MutableList<Class<out Initializer<*>>> {
        return mutableListOf(DaggerStartup::class.java)
    }
}
