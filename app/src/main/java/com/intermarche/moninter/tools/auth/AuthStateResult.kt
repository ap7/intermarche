package com.intermarche.moninter.tools.auth

import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationService
import kotlin.coroutines.suspendCoroutine

suspend fun runReFreshTokenSync(
    authorizationService: AuthorizationService,
    state: AuthState,
): AuthStateResult = suspendCoroutine { continuation ->
    state.performActionWithFreshTokens(authorizationService) { accessToken, idToken,
                                                               authException,
        ->
        continuation.resumeWith(
            Result.success(
                AuthStateResult(
                    accessToken,
                    idToken,
                    authException,
                ),
            ),
        )
    }
}

data class AuthStateResult(
    val accessToken: String?,
    val idToken: String?,
    val ex: AuthorizationException?,
)
