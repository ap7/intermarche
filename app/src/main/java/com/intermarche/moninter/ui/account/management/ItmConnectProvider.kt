package com.intermarche.moninter.ui.account.management

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.network.account.ItmConnectService
import com.intermarche.moninter.data.network.account.SignInService
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.internal.operators.single.SingleCreate
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationRequest
import net.openid.appauth.AuthorizationService
import net.openid.appauth.AuthorizationServiceConfiguration
import net.openid.appauth.ResponseTypeValues

class ItmConnectProvider(val authStateManager: AuthStateManager,
                         private val itmConnectService: ItmConnectService) {

    //================================================
    // Fields
    //================================================

    private lateinit var authServiceConfig: AuthorizationServiceConfiguration
    var authService: AuthorizationService? = null

    //================================================
    // Token request
    //================================================

    fun observeItmConnectIntentRequest(context: Context): Single<Intent> {
        return observeInitAuthService(context).andThen(SingleCreate<Intent> { emitter -> emitter.onSuccess(getItmConnectIntent(context)) })
    }


    //================================================
    // Authentication Service Initialization
    //================================================

    private fun observeInitAuthService(context: Context): Completable {
        return Completable.create { emitter ->
            AuthorizationServiceConfiguration.fetchFromUrl(
                    Uri.parse(BuildConfig.ITM_CONNECT_DISCOVERY_URL),
                    { serviceConfiguration, authorizationException ->
                        if ((authorizationException == null)) {
                            authServiceConfig = serviceConfiguration!!
                            authService = AuthorizationService(context)
                            authStateManager.replace(AuthState(authServiceConfig))
                            emitter.onComplete()
                        } else {
                            emitter.onError(Exception("failed to fetch auth configuration"))
                        }
                    })
        }
    }

    //================================================
    // ItmConnect Intent Creation
    //================================================

    private fun getItmConnectIntent(context: Context): Intent {
        val authRequestBuilder = AuthorizationRequest.Builder(
                authServiceConfig,
                AUTH_CLIENT_ID,
                ResponseTypeValues.CODE,
                Uri.parse(AUTH_REDIRECT_URI)
        )
        val builder = authService!!.createCustomTabsIntentBuilder()
        builder.setShowTitle(true)

        return authService!!.getAuthorizationRequestIntent(authRequestBuilder.build(), builder.build())
    }

    fun loadUserInfo() = itmConnectService.loadUserInfo()

}

const private val AUTH_CLIENT_ID = "red-mobile"
const private val AUTH_REDIRECT_URI = "com.intermarche.moninter://oauth2callback"
