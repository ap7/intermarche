package com.intermarche.moninter.data.local;

import com.google.gson.Gson
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.store.Store
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject

class IntermarcheLocalPreferences(private val preferencesStorage: PreferencesStorage,
                                  private val gson: Gson) : LocalPreferences {

    companion object {
        private const val STORE_KEY = "selected_store"
    }

    private val storeObservable by lazy {
        BehaviorSubject.create<Store>().apply {
            startWith(Observable.create<Store> { emitter ->
                getDriveStore()?.let(emitter::onNext)
                emitter.onComplete()
            })
        }
    }

    override fun observeStore(): Observable<Store> = storeObservable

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
}
