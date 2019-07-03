package com.intermarche.moninter.tools.analytics

import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber

/**
 * A set of tasks that will send tags upon certain events
 */
class TagTasks(private val storesManager: UserStoresManager, private val tagManager: TagManager) {

    private val compositeDisposable = CompositeDisposable()

    /* *********************************************
     * Lifecycle
     * *********************************************/

    fun init() {
        compositeDisposable += storesManager.observeStoreStatus()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.computation())
                .filter { it is StorePresent }
                .distinctUntilChanged()
                .subscribe({ tagManager.sendUserActiveStore() }, {
                    Timber.e(it)
                    CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeStoreStatus()")
                })
    }

    fun tearDown() {
        tagManager.sendTerminate()
        compositeDisposable.clear()
    }

}