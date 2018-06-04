package com.intermarche.moninter.ui.shared.logic

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import io.reactivex.Observable


private fun observeECommerceAvailability(userPreferences: LocalPreferences): Observable<Boolean> = userPreferences.observeStore()
        .map { it.value?.eCommerceIsAvailable() == true}

fun observeSearchAvailability(userPreferences: LocalPreferences): Observable<Boolean> = observeECommerceAvailability(userPreferences)