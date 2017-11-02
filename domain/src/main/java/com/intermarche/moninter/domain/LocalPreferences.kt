package com.intermarche.moninter.domain

import com.intermarche.moninter.domain.store.Store

interface LocalPreferences {
    fun saveDriveStore(store: Store)
    fun getDriveStore(): Store?
    fun removeDriveStore()
    fun containsDriveStore(): Boolean
}
