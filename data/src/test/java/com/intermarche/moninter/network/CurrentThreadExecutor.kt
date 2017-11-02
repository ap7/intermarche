package com.intermarche.moninter.network

import java.util.concurrent.Executor

class CurrentThreadExecutor() : Executor {

    override fun execute(runnable: Runnable?) {
        runnable?.run()
    }
}


