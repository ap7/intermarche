package com.intermarche.moninter.ui.shared.logic

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import io.reactivex.Observable


fun observeECommerceAvailability(userPreferences: LocalPreferences): Observable<Boolean> = userPreferences.observeStore()
        .map { it.eCommerceIsAvailable() }
        .switchIfEmpty(Observable.just(false))
        .onErrorResumeNext(Observable.just(false))

fun observeSearchAvailability(userPreferences: LocalPreferences): Observable<Boolean> = observeECommerceAvailability(userPreferences)