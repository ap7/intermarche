package com.intermarche.moninter.data.advertisement

import android.os.Bundle
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable

abstract class AdsAdapter() {

    val disposables = CompositeDisposable()

    abstract fun loadBanner(params: Bundle, onAdResultListener: OnAdResultListener?)

    fun addSubscription(disposable: Disposable) {
        disposables.add(disposable)
    }

    open fun clear() {
        disposables.clear()
    }

}