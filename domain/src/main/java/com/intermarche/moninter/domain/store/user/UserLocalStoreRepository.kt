package com.intermarche.moninter.domain.store.user

import com.intermarche.moninter.domain.store.Store

interface UserLocalStoreRepository {

    fun hasLocalStore(): Boolean
    fun getLocalStore(): Store?
    fun saveLocalStore(store: Store)
    fun clear()
    fun isStoreNewsDisplayed(id: String): Boolean
    fun storeDisplayedNewsForStore(id: String)
}

class NoLocalStoreIdFound : Throwable()
