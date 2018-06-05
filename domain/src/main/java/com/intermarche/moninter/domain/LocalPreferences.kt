package com.intermarche.moninter.domain

import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.utils.Optional
import io.reactivex.Observable

interface LocalPreferences {
    fun saveDriveStore(store: Store)
    fun getDriveStore(): Store?
    fun removeDriveStore()
    fun containsDriveStore(): Boolean
    fun observeStore(): Observable<Optional<Store>>
    fun shouldShowOnboarding(): Boolean
    fun shouldShowOnboarding(shouldShow: Boolean)
    fun hasAccessToStore(storeId: String): Boolean
    fun grantAccessToStore(storeId: String)
}
