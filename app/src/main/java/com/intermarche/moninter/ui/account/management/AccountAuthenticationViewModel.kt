package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.ext.rx.safeSubscribe


class AccountAuthenticationViewModel(localPreferences: LocalPreferences) {

    private var localStore = localPreferences.getDriveStore()
    var storeUpdated = false

    init {
        observeStore(localPreferences)
    }

    private fun observeStore(localPreferences: LocalPreferences) {
        localPreferences.observeStore()
                .safeSubscribe { store ->
                    storeUpdated = store.value != localStore
                }
    }
}
