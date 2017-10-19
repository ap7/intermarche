package com.intermarche.moninter.utils

import java.util.concurrent.Executor

class CurrentThreadExecutor() : Executor {

    override fun execute(runnable: Runnable?) {
        runnable?.run()
    }
}


