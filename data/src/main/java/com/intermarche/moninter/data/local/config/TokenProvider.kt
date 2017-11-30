package com.intermarche.moninter.data.local.config

import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.domain.OnlinePreferences


interface TokenProvider {
    fun getAccessToken(): String?
}

class ItmConnectTokenProvider(private val authStateManager: AuthStateManager) : TokenProvider {
    override fun getAccessToken() = if (authStateManager.containsState()) authStateManager.currentState.accessToken else null
}

class OldAuthenticationTokenProvider(private val onlinePreferences: OnlinePreferences) : TokenProvider {
    override fun getAccessToken() = if (onlinePreferences.containsAuthProfile()) onlinePreferences.getAuthProfile()?.accessToken else null
}