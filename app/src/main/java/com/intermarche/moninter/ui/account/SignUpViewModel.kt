package com.intermarche.moninter.ui.account

import com.intermarche.moninter.data.UserPreferences
import com.intermarche.moninter.data.store.Store
import io.reactivex.Single

class SignUpViewModel(private val userPreferences: UserPreferences) {

    fun observeSavedStore(): Single<Store> {
        return Single.create<Store> { emitter -> emitter.onSuccess(userPreferences.getStore()!!) }
    }
}