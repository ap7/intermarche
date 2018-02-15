package com.intermarche.moninter.ui.shared.logic

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import io.reactivex.Observable
import timber.log.Timber


fun observeECommerceAvailability(userPreferences: LocalPreferences): Observable<Boolean> = Observable.create<Boolean> { emitter ->
    try {
        userPreferences.getDriveStore()?.eCommerceIsAvailable() ?: false
    } catch (throwable: Throwable) {
        Timber.w(throwable)
        false
    }.let(emitter::onNext)
}

fun observeSearchAvailability(userPreferences: LocalPreferences): Observable<Boolean> = observeECommerceAvailability(userPreferences)