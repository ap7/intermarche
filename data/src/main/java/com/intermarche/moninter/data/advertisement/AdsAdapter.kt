package com.intermarche.moninter.data.advertisement

import android.app.Application
import android.os.Bundle
import android.view.View
import com.intermarche.moninter.domain.advertisement.Action
import io.reactivex.Notification
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable

abstract class AdsAdapter(applicationContext: Application) {

    val disposables = CompositeDisposable()

    abstract fun getBannerObservable(): Observable<Notification<View>>

    abstract fun loadBanner(params: Bundle?)

    abstract fun getClickObservable(): Observable<AdClickAction>

    fun addSubscription(disposable: Disposable) {
        disposables.add(disposable)
    }

    open fun clear() {
        disposables.clear()
    }

}