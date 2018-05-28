package com.intermarche.moninter.domain

import com.intermarche.moninter.domain.store.Store
import io.reactivex.Observable

interface LocalPreferences {
    fun saveDriveStore(store: Store)
    fun getDriveStore(): Store?
    fun removeDriveStore()
    fun containsDriveStore(): Boolean
    fun observeStore(): Observable<Store>
    fun shouldShowOnboarding(): Boolean
    fun shouldShowOnboarding(shouldShow: Boolean)
}
