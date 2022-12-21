package com.intermarche.moninter.statup

import android.content.Context
import android.util.Log
import androidx.startup.Initializer

class AppStartUp : Initializer<Unit> {
    override fun create(context: Context) {
        Log.d("AppStartUp", "Started")
    }

    override fun dependencies(): MutableList<Class<out Initializer<*>>> {
        return mutableListOf(
            UniqueIdGeneratorStartup::class.java
        )
    }
}
