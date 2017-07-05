package com.intermarche.moninter.data

class UserPreferences(private val preferencesStorage: PreferencesStorage) {

    companion object {
        private const val STORE_KEY = "selected_store"
    }

    fun saveStore(storeId: String) {
        preferencesStorage.save(STORE_KEY, storeId)
    }

    fun getStore(): String? {
        return preferencesStorage.get(STORE_KEY)
    }

    fun removeStore() {
        preferencesStorage.remove(STORE_KEY)
    }

    fun containsStore(): Boolean {
        return preferencesStorage.contains(STORE_KEY)
    }

}