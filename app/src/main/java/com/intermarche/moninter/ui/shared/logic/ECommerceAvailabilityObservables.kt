package com.intermarche.moninter.ui.shared.logic

import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Observable


private fun observeECommerceAvailability(storesManager: UserStoresManager): Observable<Boolean> = storesManager.observeStoreStatus()
        .map { status ->
            when (status) {
                is StorePresent -> status.store.eCommerceIsAvailable()
                else -> false
            }
        }

fun observeSearchAvailability(storesManager: UserStoresManager): Observable<Boolean> = observeECommerceAvailability(storesManager)