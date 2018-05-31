package com.intermarche.moninter.ui.shared.logic

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import io.reactivex.Observable
import timber.log.Timber


fun observeECommerceAvailability(userPreferences: LocalPreferences): Observable<Boolean> = userPreferences.observeStore().map { it.eCommerceIsAvailable() }

fun observeSearchAvailability(userPreferences: LocalPreferences): Observable<Boolean> = observeECommerceAvailability(userPreferences)