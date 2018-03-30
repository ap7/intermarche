package com.intermarche.moninter.data.local.account

import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.network.ItmInterceptor.TokenProvider
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.same
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationService
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class TokenProviderTest {

    @Mock lateinit var authStateManager: AuthStateManager
    @Mock lateinit var authorizationService: AuthorizationService
    @Mock lateinit var currentState: AuthState

    lateinit var tokenProvider: TokenProvider


    @Before
    fun before() {

        tokenProvider = ItmConnectTokenProvider(authStateManager, authorizationService)

        given(authStateManager.containsState()).willReturn(true)
        given(authStateManager.currentState).willReturn(currentState)
        given(authStateManager.currentState).willReturn(currentState)
        given(currentState.accessToken).willReturn(any())
        given(currentState.performActionWithFreshTokens(authorizationService, any()))
                .willAnswer({ invocation -> (invocation.arguments[1] as AuthState.AuthStateAction).execute("accessToken", "123", null) })


    }

    @Test
    fun should_return_no_token() {
        given(authStateManager.containsState()).willReturn(false)

        assertNull(tokenProvider.getAccessToken())
    }

    @Test
    fun should_refresh_token() {
        given(currentState.needsTokenRefresh).willReturn(true)

        tokenProvider.getAccessToken()

        BDDMockito.verify(authStateManager.currentState, once()).performActionWithFreshTokens(any(), any())
    }

    @Test
    fun should_not_refresh_token() {
        given(currentState.needsTokenRefresh).willReturn(false)

        tokenProvider.getAccessToken()

        BDDMockito.verify(authStateManager.currentState, never()).performActionWithFreshTokens(any(), any())

    }

    @Test
    fun should_save_current_auth_state() {
        given(currentState.needsTokenRefresh).willReturn(true)

        tokenProvider.getAccessToken()

        BDDMockito.verify(authStateManager, once()).saveCurrent()
    }

    @Test
    fun should_not_save_current_auth_state() {
        val fakeAuthStateAction = AuthState.AuthStateAction { _, _, _ -> Unit }
        given(currentState.performActionWithFreshTokens(same(authorizationService), any(fakeAuthStateAction)))
                .willAnswer({ invocation -> (invocation.arguments[1] as AuthState.AuthStateAction).execute(null, null, mock(AuthorizationException::class.java)) })
        given(currentState.needsTokenRefresh).willReturn(true)

        tokenProvider.getAccessToken()

        BDDMockito.verify(authStateManager, never()).saveCurrent()
    }
}
