package com.intermarche.moninter.tools.analytics

import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.statup.RxStartAppWorker
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

/**
 * A set of tasks that will send tags upon certain events
 */
class TagTasks(private val storesManager: UserStoresManager, private val tagManager: TagManager) :
    RxStartAppWorker() {

    override fun startupWork() {
        compositeDisposable += storesManager.observeStoreStatus()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.computation())
            .filter { it is StorePresent }
            .distinctUntilChanged()
            .subscribe({ tagManager.sendUserActiveStore() }, {
                Timber.e(it)
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.observeStoreStatus()"
                )
            })
    }

    override fun clear() {
        super.clear()
        tagManager.sendTerminate()
    }
}
