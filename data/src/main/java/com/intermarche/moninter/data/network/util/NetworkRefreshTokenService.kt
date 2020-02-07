package com.intermarche.moninter.data.network.util

import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.domain.utils.RefreshTokenService
import timber.log.Timber

class NetworkRefreshTokenService(val authStateManager: AuthStateManager): RefreshTokenService {

    override fun refreshToken() {
        Timber.d("Force refresh token")
        authStateManager.askForAFreshToken()
    }

}
