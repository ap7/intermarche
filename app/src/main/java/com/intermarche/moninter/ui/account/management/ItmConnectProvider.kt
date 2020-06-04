package com.intermarche.moninter.ui.account.management

import android.content.Intent
import android.net.Uri
import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.domain.account.SyncAccountService
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.internal.operators.single.SingleCreate
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationRequest
import net.openid.appauth.AuthorizationService
import net.openid.appauth.AuthorizationServiceConfiguration
import net.openid.appauth.ResponseTypeValues


class ItmConnectProvider(val authStateManager: AuthStateManager,
                         val authorizationService: AuthorizationService,
                         private val syncAccountService: SyncAccountService,
                         private val cartSyncer: ShoppingCartSyncer,
                         private val urlEnvConfig: UrlEnvConfig) {

    //================================================
    // Fields
    //================================================

    private lateinit var authServiceConfig: AuthorizationServiceConfiguration

    //================================================
    // Token request
    //================================================

    fun observeItmConnectIntentRequest(): Single<Intent> {
        return observeInitAuthService().andThen(SingleCreate<Intent> { emitter -> emitter.onSuccess(getItmConnectIntent()) })
    }


    //================================================
    // Authentication Service Initialization
    //================================================

    private fun observeInitAuthService(): Completable {
        return Completable.create { emitter ->
            AuthorizationServiceConfiguration.fetchFromUrl(
                    Uri.parse(if (LocalFeatureFlipping.isFeatureItmConnectMigrationEnabled()) urlEnvConfig.itmConnectDiscoveryUrl else urlEnvConfig.itmConnectDiscoveryUrlLegacy)
            ) { serviceConfiguration, authorizationException ->
                if ((authorizationException == null)) {
                    authServiceConfig = serviceConfiguration!!
                    val endSessionUrl = authServiceConfig.discoveryDoc!!.docJson["end_session_endpoint"].toString()
                    authStateManager.saveEndSessionUrl(endSessionUrl)
                    authStateManager.replace(AuthState(authServiceConfig))
                    emitter.onComplete()
                } else {
                    emitter.onError(Exception("failed to fetch auth configuration"))
                }
            }
        }
    }

    //================================================
    // ItmConnect Intent Creation
    //================================================

    private fun getItmConnectIntent(): Intent {
        val authRequestBuilder = AuthorizationRequest.Builder(
                authServiceConfig,
                AUTH_CLIENT_ID,
                ResponseTypeValues.CODE,
                Uri.parse(AUTH_REDIRECT_URI)
        ).setScope("offline_access")
        val builder = authorizationService.createCustomTabsIntentBuilder()
        builder.setShowTitle(true)

        return authorizationService.getAuthorizationRequestIntent(authRequestBuilder.build(), builder.build())
    }

    fun loadUserInfo(): Completable = syncAccountService.syncUserInfo()
            .doOnComplete { cartSyncer.notifyChange() }

}

private const val AUTH_CLIENT_ID = "red-mobile"
private const val AUTH_REDIRECT_URI = "com.intermarche.moninter://oauth2callback"
