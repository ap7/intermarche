package com.intermarche.moninter.startup

import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner

abstract class StartAppWorker : DefaultLifecycleObserver {
    private var isWorkStarted: Boolean = false

    init {
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    abstract fun startupWork()

    override fun onStart(owner: LifecycleOwner) {
        super.onStart(owner)
        if (!isWorkStarted) {
            startupWork()
            isWorkStarted = true
        }

        Log.e(this::class.java.simpleName, "work started")
    }

    abstract fun clear()

    override fun onDestroy(owner: LifecycleOwner) {
        super.onDestroy(owner)
        clear()
    }
}
