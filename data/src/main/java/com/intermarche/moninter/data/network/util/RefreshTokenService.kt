package com.intermarche.moninter.data.network.util

import com.intermarche.moninter.data.local.AuthStateManager
import timber.log.Timber

class RefreshTokenService(private val authStateManager: AuthStateManager) {

    fun refreshToken() {
        Timber.d("Force refresh token")
        authStateManager.askForAFreshToken()
    }

}