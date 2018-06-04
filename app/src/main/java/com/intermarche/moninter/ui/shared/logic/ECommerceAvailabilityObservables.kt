package com.intermarche.moninter.ui.shared.logic

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import io.reactivex.Observable


fun observeECommerceAvailability(userPreferences: LocalPreferences): Observable<Boolean> = userPreferences.observeStore().map { it.eCommerceIsAvailable() }

fun observeSearchAvailability(userPreferences: LocalPreferences): Observable<Boolean> = observeECommerceAvailability(userPreferences)