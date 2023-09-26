package com.intermarche.moninter.data.local.store.user

import android.app.Application
import android.content.Context
import com.google.gson.Gson
import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreNewsMessageDisplayed
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import timber.log.Timber
import java.util.concurrent.atomic.AtomicReference

class SharedPrefUserLocalStoreRepository(
    application: Application,
    private val gson: Gson,
    private val storeNewsCache: Cache<StoreNewsMessageDisplayed>,
) : UserLocalStoreRepository {

    companion object {
        private const val STORE_PREFERENCES = "STORE_PREFERENCES"
        private const val LOCAL_STORE = "LOCAL_STORE"
    }

    private val storeRef = AtomicReference<Store>()

    private val prefs = application.getSharedPreferences(STORE_PREFERENCES, Context.MODE_PRIVATE)

    override fun hasLocalStore(): Boolean = getLocalStore() != null

    override fun getLocalStore(): Store? {
        return storeRef.get() ?: prefs.getString(LOCAL_STORE, null)?.let {
            try {
                gson.fromJson(it, Store::class.java).also { store ->
                    if (store.storeNewsList == null) store.storeNewsList = emptyList()
                    storeRef.set(store)
                }
            } catch (e: Exception) {
                Timber.w(e)
                null
            }
        }
    }

    override fun saveLocalStore(store: Store) = prefs.edit()
        .putString(LOCAL_STORE, gson.toJson(store))
        .apply()
        .also { storeRef.set(store) }

    override fun clear() {
        storeRef.set(null)
        prefs.edit().clear().apply()
    }

    override fun isStoreNewsDisplayed(id: String): Boolean {
        return !(storeNewsCache.get(id)?.displayed ?: false)
    }

    override fun storeDisplayedNewsForStore(id: String) {
        storeNewsCache.put(id, StoreNewsMessageDisplayed(true))
    }
}
