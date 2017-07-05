package com.intermarche.moninter.data

class UserPreferences(private val preferencesStorage: PreferencesStorage) {

    private val storeKey: String = "selected_store"

    var storeId: String
        get() = preferencesStorage.get(storeKey)
        set(value) {
            preferencesStorage.save(storeKey, value)
        }

    fun removeStore() {
        preferencesStorage.remove(storeKey)
    }

    fun containsStore(): Boolean {
        return preferencesStorage.contains(storeKey)
    }

}