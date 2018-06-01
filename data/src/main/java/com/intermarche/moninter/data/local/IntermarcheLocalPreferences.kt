package com.intermarche.moninter.data.local

import com.google.gson.Gson
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.store.NoStoreSelectedException
import com.intermarche.moninter.domain.store.Store
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber

class IntermarcheLocalPreferences(private val preferencesStorage: PreferencesStorage,
                                  private val gson: Gson) : LocalPreferences {

    companion object {
        private const val STORE_KEY = "selected_store"
        private const val ONBOARDING_KEY = "should_display_onboarding"
    }

    private val storeObservable = BehaviorSubject.create<Store>()

    override fun observeStore(): Observable<Store> = storeObservable.startWith(Observable.create { emitter ->
        getDriveStore()?.let {
            emitter.onNext(it)
            emitter.onComplete()
        } ?: emitter.onError(NoStoreSelectedException())
    })

    override fun saveDriveStore(store: Store) {
        synchronized(this) {
            preferencesStorage.save(STORE_KEY, gson.toJson(store))
        }
        storeObservable.onNext(store)
    }

    override fun getDriveStore(): Store? {
        return synchronized(this) {
            try {
                val storeJson = preferencesStorage.get(STORE_KEY)
                storeJson?.let { gson.fromJson(it, Store::class.java) }
            } catch (e: Exception) {
                Timber.e(e)
                removeDriveStore()
                null
            }
        }
    }

    override fun removeDriveStore() {
        synchronized(this) {
            preferencesStorage.remove(STORE_KEY)
        }
    }

    override fun containsDriveStore(): Boolean {
        synchronized(this) {
            return preferencesStorage.contains(STORE_KEY)
        }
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
}
