package com.intermarche.moninter.domain

interface LocalPreferences {
    fun shouldShowOnboarding(): Boolean
    fun shouldShowOnboarding(shouldShow: Boolean)
    fun hasAccessToStore(storeId: String): Boolean
    fun grantAccessToStore(storeId: String)
}
