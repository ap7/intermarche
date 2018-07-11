package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.asValid
import com.intermarche.moninter.ext.rx.pairWithPrevious
import com.intermarche.moninter.ext.rx.safeSubscribe


class AccountAuthenticationViewModel(private val storesManager: UserStoresManager) {

    var storeUpdated = false

    init {
        observeStore()
    }

    private fun observeStore() {
        storesManager.observeStoreStatus()
                .filter { it is StorePresent }
                .map { (it as StorePresent).store }
                .pairWithPrevious()
                .filter { it.isValid }
                .map { it.asValid() }
                .safeSubscribe { (oldValue, newValue) ->
                    storeUpdated = oldValue != newValue
                }
    }
}
