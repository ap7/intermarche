package com.intermarche.moninter.ui.account.management

import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.browser.customtabs.CustomTabsIntent
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.cart.MergeCartsOnAuthUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.tools.auth.AuthStateManager
import com.intermarche.moninter.tools.auth.ManageAuthUseCase
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.account.management.ItmConnectViewModel.SingleEvent.LaunchChromeCustomTabFromIntent
import com.intermarche.moninter.ui.splash.view.LoginProvider
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import io.reactivex.Completable
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import net.openid.appauth.AuthorizationResponse.EXTRA_RESPONSE
import net.openid.appauth.AuthorizationService
import net.openid.appauth.AuthorizationService.TokenResponseCallback
import net.openid.appauth.AuthorizationServiceConfiguration
import net.openid.appauth.TokenResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
@OptIn(ExperimentalCoroutinesApi::class)
class ItmConnectViewModelTest {
    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = UnconfinedTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    private lateinit var manageAuthUseCase: ManageAuthUseCase
    private lateinit var authStateManager: AuthStateManager
    private lateinit var authorizationService: AuthorizationService
    private lateinit var exceptionReporter: ExceptionReporter
    private lateinit var mergeCartsOnAuthUseCase: MergeCartsOnAuthUseCase
    private lateinit var tagManager: TagManager
    private lateinit var userStoresManager: UserStoresManager

    private var config = mock<AuthorizationServiceConfiguration>()

    private lateinit var sharedPreferences: SharedPreferences

    private lateinit var viewModel: ItmConnectViewModel

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        try {
            mock<AuthorizationService>()
        } catch (e: Exception) {
            Assume.assumeNoException(
                "AuthorizationService is not mockable with this JDK version",
                e,
            )
        }

        manageAuthUseCase = mock()
        authStateManager = mock()
        authorizationService = mock()
        exceptionReporter = mock()
        mergeCartsOnAuthUseCase = mock()
        sharedPreferences = mock()
        tagManager = mock()
        userStoresManager = mock()

        FeatureFlippingLocal.init(sharedPreferences)

        BDDMockito.given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getAnonymousCartId()),
                any(),
            ),
        ).willReturn(false)

        viewModel = ItmConnectViewModel(
            manageAuthUseCase,
            authStateManager,
            authorizationService,
            exceptionReporter,
            mergeCartsOnAuthUseCase,
            mock(),
            LoginProvider.ITM(),
            mock(),
            tagManager,
            userStoresManager,
            testDispatcher,
        )
    }

    @Test
    fun should_fetch_config_and_build_intent_when_start_dance() =
        runTest(testDispatcher) {
            // Given
            given(manageAuthUseCase.updateServiceConfiguration()).willReturn(config)

            val intent = Intent()
            val builder = CustomTabsIntent.Builder()
            given(authorizationService.createCustomTabsIntentBuilder()).willReturn(builder)
            given(authorizationService.getAuthorizationRequestIntent(any(), any())).willReturn(
                intent,
            )

            given(mergeCartsOnAuthUseCase.isLocalCartEmpty()).willReturn(true)

            var collected = false
            val job = launch {
                viewModel.singleEvent.collect { event ->
                    assertTrue(event is LaunchChromeCustomTabFromIntent)
                    assertEquals(
                        intent,
                        (event as LaunchChromeCustomTabFromIntent).intent,
                    )
                    collected = true
                }
            }

            // When
            viewModel.checkLocalCart()

            // Then
            runCurrent()
            assertTrue(collected)
            job.cancel()
        }

    @Test
    fun should_show_check_local_cart() = runTest(testDispatcher) {
        // Given
        given(mergeCartsOnAuthUseCase.isLocalCartEmpty()).willReturn(false)

        // When
        viewModel.checkLocalCart()

        // Then
        assertTrue(viewModel.state.value.checkLocalCart)
    }

    @Test
    fun should_do_nothing_when_fusion_carts_selected() = runTest(testDispatcher) {
        // Given
        given(manageAuthUseCase.updateServiceConfiguration()).willReturn(config)

        given(mergeCartsOnAuthUseCase.isLocalCartEmpty()).willReturn(false)
        viewModel.checkLocalCart()
        viewModel.onSelectOption(MergeCartsOnAuthUseCase.MergeOptions.FUSION)

        // When
        viewModel.onValidateLocalCartChoice()

        // Then
        assertFalse(viewModel.state.value.checkLocalCart)
        verify(mergeCartsOnAuthUseCase, never()).deleteRemoteCartAfterLogin()
        verify(mergeCartsOnAuthUseCase, never()).deleteLocalCartAndEvents()
    }

    @Test
    fun should_clear_local_events_when_keep_remote_selected() = runTest(testDispatcher) {
        // Given
        given(manageAuthUseCase.updateServiceConfiguration()).willReturn(config)

        given(mergeCartsOnAuthUseCase.isLocalCartEmpty()).willReturn(false)
        viewModel.checkLocalCart()
        viewModel.onSelectOption(MergeCartsOnAuthUseCase.MergeOptions.KEEP_REMOTE)

        given(mergeCartsOnAuthUseCase.deleteLocalCartAndEvents())
            .willReturn(Completable.complete())

        // When
        viewModel.onValidateLocalCartChoice()

        // Then
        assertFalse(viewModel.state.value.checkLocalCart)
        verify(mergeCartsOnAuthUseCase, never()).deleteRemoteCartAfterLogin()
    }

    @Test
    fun should_mark_remove_distant_when_keep_local_selected() = runTest(testDispatcher) {
        // Given
        given(manageAuthUseCase.updateServiceConfiguration()).willReturn(config)

        given(mergeCartsOnAuthUseCase.isLocalCartEmpty()).willReturn(false)
        viewModel.checkLocalCart()
        viewModel.onSelectOption(MergeCartsOnAuthUseCase.MergeOptions.KEEP_LOCAL)

        // When
        viewModel.onValidateLocalCartChoice()

        // Then
        assertFalse(viewModel.state.value.checkLocalCart)
        verify(mergeCartsOnAuthUseCase, once()).deleteRemoteCartAfterLogin()
        verify(mergeCartsOnAuthUseCase, never()).deleteLocalCartAndEvents()
    }

    @Test
    fun should_update_token_on_response() {
        // Given
        val intent = Intent().also {
            it.putExtra(
                EXTRA_RESPONSE,
                """{
                    "request": {
                        "configuration": {
                            "authorizationEndpoint": "test",
                            "tokenEndpoint": "test"
                        },
                        "clientId": "test",
                        "responseType": "test",
                        "redirectUri": "https://test.com"
                    },
                    "code": "test",
                    "scope": "test"
                }""",
            )
        }

        given(
            authorizationService.performTokenRequest(
                any(),
                any(),
            ),
        ).willAnswer { invocation -> invocation.callRealMethod() }

        // When
        viewModel.handleItmConnectResponse(intent)

        // Then
        verify(authStateManager).updateAfterAuthorization(any(), any())
    }

    @Test
    fun should_load_user_data_connect_success() {
        // Given
        val intent = Intent().also {
            it.putExtra(
                EXTRA_RESPONSE,
                """{
                    "request": {
                        "configuration": {
                            "authorizationEndpoint": "test",
                            "tokenEndpoint": "test"
                        },
                        "clientId": "test",
                        "responseType": "test",
                        "redirectUri": "https://test.com"
                    },
                    "code": "test",
                    "scope": "test"
                }""",
            )
        }

        val tokenResponse: TokenResponse = mock()

        given(authorizationService.performTokenRequest(any(), any())).willAnswer { invocation ->
            (invocation.getArgument(1) as TokenResponseCallback)
                .onTokenRequestCompleted(tokenResponse, null)
        }

        given(manageAuthUseCase.loadDataOnConnect()).willReturn(Single.just(mock()))

        // When
        viewModel.handleItmConnectResponse(intent)

        // Then
    }

    /*

        @Test
        fun should_load_user_info_trigger_a_sign_in_event() {
            //given
            given(syncAccountService.syncUserInfo()).willAnswer { Completable.complete() }
            //when
            itmConnectProvider.loadUserInfo().test()
            //then
            verify(cartSyncer, once()).notifyChange()
        }

        @Test
        fun should_a_failed_load_user_info_not_trigger_a_sign_in_event() {
            //given
            given(syncAccountService.syncUserInfo()).willAnswer { Completable.error(Throwable()) }
            //when
            itmConnectProvider.loadUserInfo().test()
            //then
            verify(cartSyncer, never()).notifyChange()
        }

     */
    @SuppressWarnings("MaxLineLength")
    private val authServiceConfigJSONString = """{
    "authorizationEndpoint": "https://homologation-itmconnect.intermarche.com/auth/realms/red-mobile-homologation/protocol/openid-connect/auth",
    "discoveryDoc": {
        "authorization_endpoint": "https://homologation-itmconnect.intermarche.com/auth/realms/red-mobile-homologation/protocol/openid-connect/auth",
        "check_session_iframe": "https://homologation-itmconnect.intermarche.com/auth/realms/red-mobile-homologation/protocol/openid-connect/login-status-iframe.html",
        "claim_types_supported": [
            "normal"
        ],
        "claims_parameter_supported": false,
        "claims_supported": [
            "aud",
            "sub",
            "iss",
            "auth_time",
            "name",
            "given_name",
            "family_name",
            "preferred_username",
            "email",
            "acr"
        ],
        "code_challenge_methods_supported": [
            "plain",
            "S256"
        ],
        "end_session_endpoint": "https://homologation-itmconnect.intermarche.com/auth/realms/red-mobile-homologation/protocol/openid-connect/logout",
        "grant_types_supported": [
            "authorization_code",
            "implicit",
            "refresh_token",
            "password",
            "client_credentials"
        ],
        "id_token_encryption_alg_values_supported": [
            "RSA-OAEP",
            "RSA1_5"
        ],
        "id_token_encryption_enc_values_supported": [
            "A128GCM",
            "A128CBC-HS256"
        ],
        "id_token_signing_alg_values_supported": [
            "PS384",
            "ES384",
            "RS384",
            "HS256",
            "HS512",
            "ES256",
            "RS256",
            "HS384",
            "ES512",
            "PS256",
            "PS512",
            "RS512"
        ],
        "introspection_endpoint": "https://homologation-itmconnect.intermarche.com/auth/realms/red-mobile-homologation/protocol/openid-connect/token/introspect",
        "issuer": "https://homologation-itmconnect.intermarche.com/auth/realms/red-mobile-homologation",
        "jwks_uri": "https://homologation-itmconnect.intermarche.com/auth/realms/red-mobile-homologation/protocol/openid-connect/certs",
        "registration_endpoint": "https://homologation-itmconnect.intermarche.com/auth/realms/red-mobile-homologation/clients-registrations/openid-connect",
        "request_object_signing_alg_values_supported": [
            "PS384",
            "ES384",
            "RS384",
            "HS256",
            "HS512",
            "ES256",
            "RS256",
            "HS384",
            "ES512",
            "PS256",
            "PS512",
            "RS512",
            "none"
        ],
        "request_parameter_supported": true,
        "request_uri_parameter_supported": true,
        "response_modes_supported": [
            "query",
            "fragment",
            "form_post"
        ],
        "response_types_supported": [
            "code",
            "none",
            "id_token",
            "token",
            "id_token token",
            "code id_token",
            "code token",
            "code id_token token"
        ],
        "scopes_supported": [
            "openid",
            "profile",
            "email",
            "address",
            "phone",
            "offline_access",
            "roles",
            "web-origins",
            "microprofile-jwt"
        ],
        "subject_types_supported": [
            "public",
            "pairwise"
        ],
        "tls_client_certificate_bound_access_tokens": true,
        "token_endpoint": "https://homologation-itmconnect.intermarche.com/auth/realms/red-mobile-homologation/protocol/openid-connect/token",
        "token_endpoint_auth_methods_supported": [
            "private_key_jwt",
            "client_secret_basic",
            "client_secret_post",
            "tls_client_auth",
            "client_secret_jwt"
        ],
        "token_endpoint_auth_signing_alg_values_supported": [
            "PS384",
            "ES384",
            "RS384",
            "HS256",
            "HS512",
            "ES256",
            "RS256",
            "HS384",
            "ES512",
            "PS256",
            "PS512",
            "RS512"
        ],
        "token_introspection_endpoint": "https://homologation-itmconnect.intermarche.com/auth/realms/red-mobile-homologation/protocol/openid-connect/token/introspect",
        "userinfo_endpoint": "https://homologation-itmconnect.intermarche.com/auth/realms/red-mobile-homologation/protocol/openid-connect/userinfo",
        "userinfo_signing_alg_values_supported": [
            "PS384",
            "ES384",
            "RS384",
            "HS256",
            "HS512",
            "ES256",
            "RS256",
            "HS384",
            "ES512",
            "PS256",
            "PS512",
            "RS512",
            "none"
        ]
    },
    "endSessionEndpoint": "https://homologation-itmconnect.intermarche.com/auth/realms/red-mobile-homologation/protocol/openid-connect/logout",
    "registrationEndpoint": "https://homologation-itmconnect.intermarche.com/auth/realms/red-mobile-homologation/clients-registrations/openid-connect",
    "tokenEndpoint": "https://homologation-itmconnect.intermarche.com/auth/realms/red-mobile-homologation/protocol/openid-connect/token"
}"""
}
