package com.intermarche.moninter.startup

import io.reactivex.disposables.CompositeDisposable

abstract class RxStartAppWorker : StartAppWorker() {
    protected val compositeDisposable = CompositeDisposable()
    override fun clear() {
        compositeDisposable.clear()
    }
}
