package com.intermarche.moninter.core

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.asValid
import com.intermarche.moninter.ext.rx.pairWithPrevious
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendUserActiveStore
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber

/**
 * A helper class that exposes an observer to track store updates
 */
class StoreUpdatesTracker(localPreferences: LocalPreferences, private val tagManager: TagManager) {

    private val storeUpdatesSubject: BehaviorSubject<Boolean> = BehaviorSubject.createDefault(false)
    private val disposables = CompositeDisposable()

    init {
        observeStoreUpdates(localPreferences)
    }

    private fun observeStoreUpdates(localPreferences: LocalPreferences) {
        disposables += localPreferences.observeStore()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .pairWithPrevious()
                .filter { it.isValid }
                .map { pair -> pair.asValid().new.value != pair.asValid().old.value }
                .subscribe({ wasUpdated ->
                               storeUpdatesSubject.onNext(wasUpdated)
                               if (wasUpdated) {
                                   tagManager.sendUserActiveStore()
                               }
                           },
                           { error -> Timber.w(error) })
    }

    fun observeUpdatesSubject() = storeUpdatesSubject

    fun release() = disposables.clear()

}
