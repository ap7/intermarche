package com.intermarche.moninter.data.local.account

import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.network.ItmInterceptor.TokenProvider
import com.intermarche.moninter.domain.OnlinePreferences


class ItmConnectTokenProvider(private val authStateManager: AuthStateManager) : TokenProvider {
    override fun getAccessToken() = if (authStateManager.containsState()) authStateManager.currentState.accessToken else null
}

class OldAuthenticationTokenProvider(private val onlinePreferences: OnlinePreferences) : TokenProvider {
    override fun getAccessToken() = if (onlinePreferences.containsAuthProfile()) onlinePreferences.getAuthProfile()?.accessToken else null
}