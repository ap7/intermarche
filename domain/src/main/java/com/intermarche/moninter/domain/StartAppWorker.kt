package com.intermarche.moninter.domain

import io.reactivex.disposables.CompositeDisposable

abstract class StartAppWorker() {
    val compositeDisposable = CompositeDisposable()
    abstract fun work()
    open fun tearDown() {
        compositeDisposable.clear()
    }
}
