package com.intermarche.moninter.auth

import com.intermarche.moninter.data.network.ItmInterceptor.TokenProvider
import com.intermarche.moninter.tools.auth.AuthStateManager
import com.intermarche.moninter.tools.auth.ItmConnectTokenProvider
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.same
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationService
import org.junit.Assert.assertFalse
import org.junit.Assume.assumeNoException
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito
import org.mockito.Mockito.never
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner.Silent::class)
class TokenProviderTest {

    private val authStateManager: AuthStateManager = mock()

    private lateinit var authorizationService: AuthorizationService

    private val currentState: AuthState = mock()

    private lateinit var tokenProvider: TokenProvider

    @Before
    fun before() {
        try {
            authorizationService = mock()
        } catch (e: Throwable) {
            // Depending on JDK implementation, this class may not be mockable
            assumeNoException(e)
        }

        tokenProvider = ItmConnectTokenProvider(authStateManager, authorizationService, mock())

        given(authStateManager.containsState()).willReturn(true)
        given(authStateManager.currentState).willReturn(currentState)
        given(currentState.accessToken).willReturn(any())
        given(currentState.performActionWithFreshTokens(authorizationService, any()))
            .willAnswer { invocation ->
                (invocation.arguments[1] as AuthState.AuthStateAction).execute(
                    "accessToken",
                    "123",
                    null,
                )
            }
    }

    @Test
    fun should_return_no_token() {
        given(authStateManager.currentState.isAuthorized).willReturn(false)

        assertFalse(tokenProvider.isAuthorized())
    }

    @Test
    fun should_refresh_token() {
        // given
        given(currentState.needsTokenRefresh).willReturn(true)
        given(currentState.refreshToken).willReturn("refresh token")

        // when
        tokenProvider.getRefreshToken(false)

        // then
        BDDMockito.verify(authStateManager.currentState, once())
            .performActionWithFreshTokens(any(), any())
    }

    @Test
    fun should_not_refresh_token() {
        // given
        given(currentState.needsTokenRefresh).willReturn(false)

        // when
        tokenProvider.getRefreshToken(false)

        // then
        BDDMockito.verify(authStateManager.currentState, never())
            .performActionWithFreshTokens(any(), any())
    }

    @Test
    fun should_save_current_auth_state() {
        // given
        given(currentState.needsTokenRefresh).willReturn(true)
        given(currentState.refreshToken).willReturn("refresh token")

        // when
        tokenProvider.getRefreshToken(false)

        // then
        BDDMockito.verify(authStateManager, once()).saveCurrent()
    }

    @Test
    fun should_not_refresh_token_when_refresh_token_is_null() {
        // given
        given(currentState.needsTokenRefresh).willReturn(true)
        given(currentState.refreshToken).willReturn(null)

        // when
        tokenProvider.getRefreshToken(false)

        // then
        BDDMockito.verify(authStateManager.currentState, never())
            .performActionWithFreshTokens(any(), any())
    }

    @Test
    fun should_not_save_current_auth_state() {
        val fakeAuthStateAction = AuthState.AuthStateAction { _, _, _ -> Unit }
        given(
            currentState.performActionWithFreshTokens(
                same(authorizationService),
                any(fakeAuthStateAction),
            ),
        )
            .willAnswer({ invocation ->
                (invocation.arguments[1] as AuthState.AuthStateAction).execute(
                    null,
                    null,
                    mock(AuthorizationException::class.java),
                )
            })
        given(currentState.needsTokenRefresh).willReturn(true)

        tokenProvider.getRefreshToken(false)

        BDDMockito.verify(authStateManager, never()).saveCurrent()
    }
}
