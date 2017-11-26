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

    private val storeIdObservable = BehaviorSubject.create<String>()

    override fun observe(): Observable<String> = storeIdObservable.startWith(Observable.create<String> { emitter ->
        getDriveStore()?.id?.let(emitter::onNext)
        emitter.onComplete()
    })

    override fun saveDriveStore(store: Store) {
        synchronized(this) {
            preferencesStorage.save(STORE_KEY, gson.toJson(store))
        }
        storeIdObservable.onNext(store.id)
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
