package com.intermarche.moninter.data.local

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.PreferencesStorage

class IntermarcheLocalPreferences(private val preferencesStorage: PreferencesStorage) : LocalPreferences {

    companion object {
        private const val ONBOARDING_KEY = "should_display_onboarding"
        private const val USER_PRIVATE_STORES = "user_private_stores"
    }

    override fun shouldShowOnboarding(): Boolean {
        synchronized(this) {
            return preferencesStorage.get(ONBOARDING_KEY)?.toBoolean() ?: true
        }
    }

    override fun shouldShowOnboarding(shouldShow: Boolean) {
        synchronized(this) {
            preferencesStorage.save(ONBOARDING_KEY, shouldShow.toString())
        }
    }

    override fun hasAccessToStore(storeId: String): Boolean {
        synchronized(this) {
            return preferencesStorage.getSet(USER_PRIVATE_STORES).contains(storeId)
        }
    }

    override fun grantAccessToStore(storeId: String) {
        synchronized(this) {
            preferencesStorage.addToSet(USER_PRIVATE_STORES, storeId)
        }
    }
}
