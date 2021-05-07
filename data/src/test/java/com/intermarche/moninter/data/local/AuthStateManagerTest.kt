package com.intermarche.moninter.data.local

import android.net.Uri
import android.os.Build
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.auth.AuthServiceConfiguration
import com.intermarche.moninter.utils.eq
import org.bouncycastle.asn1.pkcs.AuthenticatedSafe
import org.json.JSONObject
import org.json.JSONString
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.junit.MockitoJUnitRunner
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.P])
class AuthStateManagerTest {

    @Mock lateinit var preferencesStorage: PreferencesStorage

    private lateinit var manager: AuthStateManager

    @Before
    fun setup() {
        MockitoAnnotations.initMocks(this)
        given(preferencesStorage.get(eq("state"))).willReturn(authStateJSONString)
        manager = AuthStateManager(preferencesStorage)
    }

    @Test
    fun should_update_config() {
        // Given
        val authServiceConfig = AuthServiceConfiguration(
                endSessionEndPoint = "https://homologation-itmconnect.intermarche.com/auth/realms/red-mobile-homologation/protocol/openid-connect/logout",
                jsonValue = authServiceConfigJSONString)

        // When
        manager.updateServiceConfig(authServiceConfig)

        // Then
        println(manager.currentState.jsonSerializeString())
        assertFalse(manager.currentState.jsonSerializeString().contains("ppr-itmconnect"))
        assertTrue(manager.currentState.jsonSerializeString().contains("homologation-itmconnect"))

    }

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



    private val authStateJSONString = """{
    "lastAuthorizationResponse": {
        "additional_parameters": {
            "session_state": "a27b74a0-2a53-4018-9811-4a066c8cb7dd"
        },
        "code": "eyJhbGciOiJkaXIiLCJlbmMiOiJBMTI4Q0JDLUhTMjU2In0..3jcejUZQkuY2Q3tqtwOHNQ.N45JN1YgldSmeOarRO_1hITwm9CamswahZzdJlomBD_nTFLq6UJ40Y85oDsjd6GMP45ODZhM_i6kyymp1ZOYl_XIj6P__JVjpjj6P8jfz5KYM9gPn1F5VEdJdrgoLjM6ddh1REQTan-8pTIGNZD_WzY7ok88-VunHCUYRJ-lvwrsMuF9Das7uHEZSTj1PLhj__zuOtFhj0FWhOB7QAAf9KLaQdzphyMa51IdnPKP-qheOI45m3_n1bNCAQZwtgIS.EBv8cpGSaqtc3GXpmBrLcw",
        "request": {
            "additionalParameters": {
            },
            "clientId": "red-mobile",
            "codeVerifier": "g2B9iFGFglUWbHPZMG2m7VQ83-LRh4dPfmVqE_errvMPa5HYZp9thJWtzp2w4DA8p89OFgWZXr1yJOf0qcPabQ",
            "codeVerifierChallenge": "Zw8ERKbSFBUo-TsRukz8SG4VBwp6ANq7a-9Sv26Mv6Q",
            "codeVerifierChallengeMethod": "S256",
            "configuration": {
                "authorizationEndpoint": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/protocol/openid-connect/auth",
                "discoveryDoc": {
                    "authorization_endpoint": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/protocol/openid-connect/auth",
                    "check_session_iframe": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/protocol/openid-connect/login-status-iframe.html",
                    "claim_types_supported": [
                        "normal"
                    ],
                    "claims_parameter_supported": false,
                    "claims_supported": [
                        "sub",
                        "iss",
                        "auth_time",
                        "name",
                        "given_name",
                        "family_name",
                        "preferred_username",
                        "email"
                    ],
                    "end_session_endpoint": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/protocol/openid-connect/logout",
                    "grant_types_supported": [
                        "authorization_code",
                        "implicit",
                        "refresh_token",
                        "password",
                        "client_credentials"
                    ],
                    "id_token_signing_alg_values_supported": [
                        "RS256"
                    ],
                    "issuer": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation",
                    "jwks_uri": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/protocol/openid-connect/certs",
                    "registration_endpoint": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/clients-registrations/openid-connect",
                    "request_object_signing_alg_values_supported": [
                        "none",
                        "RS256"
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
                        "offline_access"
                    ],
                    "subject_types_supported": [
                        "public",
                        "pairwise"
                    ],
                    "token_endpoint": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/protocol/openid-connect/token",
                    "token_endpoint_auth_methods_supported": [
                        "private_key_jwt",
                        "client_secret_basic",
                        "client_secret_post"
                    ],
                    "token_endpoint_auth_signing_alg_values_supported": [
                        "RS256"
                    ],
                    "token_introspection_endpoint": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/protocol/openid-connect/token/introspect",
                    "userinfo_endpoint": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/protocol/openid-connect/userinfo",
                    "userinfo_signing_alg_values_supported": [
                        "RS256"
                    ]
                },
                "endSessionEndpoint": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/protocol/openid-connect/logout",
                "registrationEndpoint": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/clients-registrations/openid-connect",
                "tokenEndpoint": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/protocol/openid-connect/token"
            },
            "nonce": "8pev2mNSqtLsAkm1FOx-SQ",
            "redirectUri": "com.intermarche.moninter://oauth2callback",
            "responseType": "code",
            "scope": "offline_access",
            "state": "S_t8xB5mXCoItBHfD3bKfQ"
        },
        "state": "S_t8xB5mXCoItBHfD3bKfQ"
    },
    "mLastTokenResponse": {
        "access_token": "eyJhbGciOiJSUzI1NiIsInR5cCIgOiAiSldUIiwia2lkIiA6ICJhS3BOOU5CQUNJYmZZX3pTT0p0S1RKOGtleFg1Q0FodERHMHRlamdXYVVRIn0.eyJqdGkiOiI2MTczNzgyZi01NmNiLTQzNWItYmI0Yy05NmRhMTZkZTAyOTYiLCJleHAiOjE2MTk1MjQxODUsIm5iZiI6MCwiaWF0IjoxNjE5NTIzODg1LCJpc3MiOiJodHRwczovL3Bwci1pdG1jb25uZWN0Lm1vdXNxdWV0YWlyZXMuY29tL2F1dGgvcmVhbG1zL3JlZC1tb2JpbGUtaG9tb2xvZ2F0aW9uIiwiYXVkIjoicmVkLW1vYmlsZSIsInN1YiI6ImY6NzU5MTdjNDQtNDNmNS00NjVjLWJlZTYtMzQwNmY5ZDFkMjRhOmI4NmM5NDA5LWZiOTAtNDhiNS1iOGMyLWEyYTVhOWZmODg1YyIsInR5cCI6IkJlYXJlciIsImF6cCI6InJlZC1tb2JpbGUiLCJub25jZSI6IjhwZXYybU5TcXRMc0FrbTFGT3gtU1EiLCJhdXRoX3RpbWUiOjE2MTk1MjM4NzgsInNlc3Npb25fc3RhdGUiOiJhMjdiNzRhMC0yYTUzLTQwMTgtOTgxMS00YTA2NmM4Y2I3ZGQiLCJhY3IiOiIxIiwiYWxsb3dlZC1vcmlnaW5zIjpbIioiXSwicmVhbG1fYWNjZXNzIjp7InJvbGVzIjpbIm9mZmxpbmVfYWNjZXNzIiwidW1hX2F1dGhvcml6YXRpb24iXX0sInJlc291cmNlX2FjY2VzcyI6eyJhY2NvdW50Ijp7InJvbGVzIjpbIm1hbmFnZS1hY2NvdW50IiwibWFuYWdlLWFjY291bnQtbGlua3MiLCJ2aWV3LXByb2ZpbGUiXX19LCJyY1Rva2VuIjoiYTYzN2EwZjktNjYyNC00MGM1LTkxYjctMDM2MmI1ZWNlNTM0IiwicmVxdWFsaWYiOiJmYWxzZSIsInBkdiI6IjA2NTMzIiwiZWNvbVRva2VuIjoibnVsbCIsIm5hbWUiOiJHdWlsbGF1bWUgSkFDUVVFVCIsInJjSWQiOiJiODZjOTQwOS1mYjkwLTQ4YjUtYjhjMi1hMmE1YTlmZjg4NWMiLCJnaXZlbl9uYW1lIjoiR3VpbGxhdW1lIiwiZmFtaWx5X25hbWUiOiJKQUNRVUVUIiwiZW1haWwiOiJndWlsbGF1bWUuamFjcXVldC1leHRAbW91c3F1ZXRhaXJlcy5jb20iLCJpc1BybyI6ZmFsc2UsImNpdmlsaXRlIjoiMSJ9.Wkb7PnO5ftio75eDbb1y5WaBtb8lCagxvnHwJGvHx0PDOk6k6M_gGBjuHrpZNtGuPOYZJNS5BHVIpHfEaeHeCE4Acz6fydjpSsXzk-_6CVWfbjPgpwBcGOvCzlg_8lwIjqRFL2sKKM0WUgt6BFAbSMIa9APsL18MbbCav_ZRjDPXXXIK2z53VMp3EFHVz4-iSz28J1VvzVlsEnWPEeFSr3FZ92MFR09SRzc6X1XKHMj6Ky0zDFZHzr6gYBqtvWdxkWgekQmvVvguoG7R-ZY10VI5lMlR-pLEMBxXyRxIHJ-8H2ZOd9Yi-Xs3odUgjm98_PoppI4KESHB6MKddkGfwA",
        "additionalParameters": {
            "not-before-policy": "1593443281",
            "refresh_expires_in": "0",
            "session_state": "a27b74a0-2a53-4018-9811-4a066c8cb7dd"
        },
        "expires_at": 1619524185890,
        "refresh_token": "eyJhbGciOiJSUzI1NiIsInR5cCIgOiAiSldUIiwia2lkIiA6ICJhS3BOOU5CQUNJYmZZX3pTT0p0S1RKOGtleFg1Q0FodERHMHRlamdXYVVRIn0.eyJqdGkiOiIxZmM2YjJlMy03MDVmLTQ3ZDAtYmU0MC1kYjQyYmI1YzA3MmUiLCJleHAiOjAsIm5iZiI6MCwiaWF0IjoxNjE5NTIzODg1LCJpc3MiOiJodHRwczovL3Bwci1pdG1jb25uZWN0Lm1vdXNxdWV0YWlyZXMuY29tL2F1dGgvcmVhbG1zL3JlZC1tb2JpbGUtaG9tb2xvZ2F0aW9uIiwiYXVkIjoicmVkLW1vYmlsZSIsInN1YiI6ImY6NzU5MTdjNDQtNDNmNS00NjVjLWJlZTYtMzQwNmY5ZDFkMjRhOmI4NmM5NDA5LWZiOTAtNDhiNS1iOGMyLWEyYTVhOWZmODg1YyIsInR5cCI6Ik9mZmxpbmUiLCJhenAiOiJyZWQtbW9iaWxlIiwibm9uY2UiOiI4cGV2Mm1OU3F0THNBa20xRk94LVNRIiwiYXV0aF90aW1lIjowLCJzZXNzaW9uX3N0YXRlIjoiYTI3Yjc0YTAtMmE1My00MDE4LTk4MTEtNGEwNjZjOGNiN2RkIiwicmVhbG1fYWNjZXNzIjp7InJvbGVzIjpbIm9mZmxpbmVfYWNjZXNzIiwidW1hX2F1dGhvcml6YXRpb24iXX0sInJlc291cmNlX2FjY2VzcyI6eyJhY2NvdW50Ijp7InJvbGVzIjpbIm1hbmFnZS1hY2NvdW50IiwibWFuYWdlLWFjY291bnQtbGlua3MiLCJ2aWV3LXByb2ZpbGUiXX19fQ.crTMCf5awgB5tXajTgGfd8YxWDO_wlu-ml4UIuFm-QPII66WyND_x8w9RkOb1fJHAEhlnsT8CRETmsO_w4ngb5NlId1koOIpexR0xFzIxZpWOEclGA6kroslor4LO03TRRnl0YrP9UF5KIC8q8JpdTwKqvnLqKSYMix6fGgtV4-OD16Btq3KQYM-_iGG9vTRge6Uyopw5deHmA0SFdsS1k0F9WfJLB0_rFQmpOSbLIT93EZsqb8SCJQd8TL8nF4vo50MDy8J40qdWZBHwRM_BGp7e9MDjEKhdCn-6AZuzKuBlkFpdV5OIjJhhmsL1aJ__4y3SL5B4SUm353B2meSuA",
        "request": {
            "additionalParameters": {
            },
            "clientId": "red-mobile",
            "configuration": {
                "authorizationEndpoint": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/protocol/openid-connect/auth",
                "discoveryDoc": {
                    "authorization_endpoint": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/protocol/openid-connect/auth",
                    "check_session_iframe": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/protocol/openid-connect/login-status-iframe.html",
                    "claim_types_supported": [
                        "normal"
                    ],
                    "claims_parameter_supported": false,
                    "claims_supported": [
                        "sub",
                        "iss",
                        "auth_time",
                        "name",
                        "given_name",
                        "family_name",
                        "preferred_username",
                        "email"
                    ],
                    "end_session_endpoint": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/protocol/openid-connect/logout",
                    "grant_types_supported": [
                        "authorization_code",
                        "implicit",
                        "refresh_token",
                        "password",
                        "client_credentials"
                    ],
                    "id_token_signing_alg_values_supported": [
                        "RS256"
                    ],
                    "issuer": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation",
                    "jwks_uri": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/protocol/openid-connect/certs",
                    "registration_endpoint": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/clients-registrations/openid-connect",
                    "request_object_signing_alg_values_supported": [
                        "none",
                        "RS256"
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
                        "offline_access"
                    ],
                    "subject_types_supported": [
                        "public",
                        "pairwise"
                    ],
                    "token_endpoint": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/protocol/openid-connect/token",
                    "token_endpoint_auth_methods_supported": [
                        "private_key_jwt",
                        "client_secret_basic",
                        "client_secret_post"
                    ],
                    "token_endpoint_auth_signing_alg_values_supported": [
                        "RS256"
                    ],
                    "token_introspection_endpoint": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/protocol/openid-connect/token/introspect",
                    "userinfo_endpoint": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/protocol/openid-connect/userinfo",
                    "userinfo_signing_alg_values_supported": [
                        "RS256"
                    ]
                },
                "endSessionEndpoint": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/protocol/openid-connect/logout",
                "registrationEndpoint": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/clients-registrations/openid-connect",
                "tokenEndpoint": "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-homologation/protocol/openid-connect/token"
            },
            "grantType": "refresh_token",
            "refreshToken": "eyJhbGciOiJSUzI1NiIsInR5cCIgOiAiSldUIiwia2lkIiA6ICJhS3BOOU5CQUNJYmZZX3pTT0p0S1RKOGtleFg1Q0FodERHMHRlamdXYVVRIn0.eyJqdGkiOiIzNjVmMTY2OS1hMzdjLTRiNzMtYjVmMi00MzM2YzA5MjI0OWYiLCJleHAiOjAsIm5iZiI6MCwiaWF0IjoxNjE5NTIzODc5LCJpc3MiOiJodHRwczovL3Bwci1pdG1jb25uZWN0Lm1vdXNxdWV0YWlyZXMuY29tL2F1dGgvcmVhbG1zL3JlZC1tb2JpbGUtaG9tb2xvZ2F0aW9uIiwiYXVkIjoicmVkLW1vYmlsZSIsInN1YiI6ImY6NzU5MTdjNDQtNDNmNS00NjVjLWJlZTYtMzQwNmY5ZDFkMjRhOmI4NmM5NDA5LWZiOTAtNDhiNS1iOGMyLWEyYTVhOWZmODg1YyIsInR5cCI6Ik9mZmxpbmUiLCJhenAiOiJyZWQtbW9iaWxlIiwibm9uY2UiOiI4cGV2Mm1OU3F0THNBa20xRk94LVNRIiwiYXV0aF90aW1lIjowLCJzZXNzaW9uX3N0YXRlIjoiYTI3Yjc0YTAtMmE1My00MDE4LTk4MTEtNGEwNjZjOGNiN2RkIiwicmVhbG1fYWNjZXNzIjp7InJvbGVzIjpbIm9mZmxpbmVfYWNjZXNzIiwidW1hX2F1dGhvcml6YXRpb24iXX0sInJlc291cmNlX2FjY2VzcyI6eyJhY2NvdW50Ijp7InJvbGVzIjpbIm1hbmFnZS1hY2NvdW50IiwibWFuYWdlLWFjY291bnQtbGlua3MiLCJ2aWV3LXByb2ZpbGUiXX19fQ.DpLfE_1wshTfmhQ88TNxFP2mEz4qYxYZ1jzVcLOHzMj2z7yo3--65dbX_DO8SdkxATWCcw17-VWOcSZnmoZtO24WFK9LudpANmkUQinlqpOw-o9_DpmgPg5zPztwyPmBOQniHa6xv2bl0xuXbyWJZBBIGSz5HOyT0ie2lsq1HveTwq4KSSalW6hw_RL4PNKIcYOKGWwarqFxmQrdVsUmN_DNlRBn6nsn9SKoG9E5MYqF1cv9Clob73WJj_j7GBypJj6pk-_scpzr0AfRtxVNOKAqN7U00ncr75tEQvDJ6ITBke5gyMV9UurGWkX32VlAjRJM6SYAjqlFicJ0I7Znhg"
        },
        "scope": "offline_access",
        "token_type": "bearer"
    },
    "refreshToken": "eyJhbGciOiJSUzI1NiIsInR5cCIgOiAiSldUIiwia2lkIiA6ICJhS3BOOU5CQUNJYmZZX3pTT0p0S1RKOGtleFg1Q0FodERHMHRlamdXYVVRIn0.eyJqdGkiOiIxZmM2YjJlMy03MDVmLTQ3ZDAtYmU0MC1kYjQyYmI1YzA3MmUiLCJleHAiOjAsIm5iZiI6MCwiaWF0IjoxNjE5NTIzODg1LCJpc3MiOiJodHRwczovL3Bwci1pdG1jb25uZWN0Lm1vdXNxdWV0YWlyZXMuY29tL2F1dGgvcmVhbG1zL3JlZC1tb2JpbGUtaG9tb2xvZ2F0aW9uIiwiYXVkIjoicmVkLW1vYmlsZSIsInN1YiI6ImY6NzU5MTdjNDQtNDNmNS00NjVjLWJlZTYtMzQwNmY5ZDFkMjRhOmI4NmM5NDA5LWZiOTAtNDhiNS1iOGMyLWEyYTVhOWZmODg1YyIsInR5cCI6Ik9mZmxpbmUiLCJhenAiOiJyZWQtbW9iaWxlIiwibm9uY2UiOiI4cGV2Mm1OU3F0THNBa20xRk94LVNRIiwiYXV0aF90aW1lIjowLCJzZXNzaW9uX3N0YXRlIjoiYTI3Yjc0YTAtMmE1My00MDE4LTk4MTEtNGEwNjZjOGNiN2RkIiwicmVhbG1fYWNjZXNzIjp7InJvbGVzIjpbIm9mZmxpbmVfYWNjZXNzIiwidW1hX2F1dGhvcml6YXRpb24iXX0sInJlc291cmNlX2FjY2VzcyI6eyJhY2NvdW50Ijp7InJvbGVzIjpbIm1hbmFnZS1hY2NvdW50IiwibWFuYWdlLWFjY291bnQtbGlua3MiLCJ2aWV3LXByb2ZpbGUiXX19fQ.crTMCf5awgB5tXajTgGfd8YxWDO_wlu-ml4UIuFm-QPII66WyND_x8w9RkOb1fJHAEhlnsT8CRETmsO_w4ngb5NlId1koOIpexR0xFzIxZpWOEclGA6kroslor4LO03TRRnl0YrP9UF5KIC8q8JpdTwKqvnLqKSYMix6fGgtV4-OD16Btq3KQYM-_iGG9vTRge6Uyopw5deHmA0SFdsS1k0F9WfJLB0_rFQmpOSbLIT93EZsqb8SCJQd8TL8nF4vo50MDy8J40qdWZBHwRM_BGp7e9MDjEKhdCn-6AZuzKuBlkFpdV5OIjJhhmsL1aJ__4y3SL5B4SUm353B2meSuA",
    "scope": "offline_access"
}"""
}