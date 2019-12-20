package com.intermarche.moninter.data.advertisement

import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable

abstract class AdsAdapter() {

    val disposables = CompositeDisposable()

    abstract fun loadBanner(pdvId: String, pageType: String, onAdResultListener: OnAdResultListener?)

    fun addSubscription(disposable: Disposable) {
        disposables.add(disposable)
    }

    open fun clear() {
        disposables.clear()
    }

}