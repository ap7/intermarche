package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.domain.auth.AuthServiceConfiguration
import com.intermarche.moninter.domain.auth.ManageAuthUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.account.management.ItmConnectRedirections.Finish

import com.intermarche.moninter.ui.account.management.ItmConnectRedirections.RequestCode
import com.intermarche.moninter.ui.account.management.ItmConnectRedirections.SignOut
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationRequest
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.AuthorizationService
import net.openid.appauth.AuthorizationServiceConfiguration
import net.openid.appauth.ResponseTypeValues

class ItmConnectViewModel(
        private val manageAuthUseCase: ManageAuthUseCase,
        private val authStateManager: AuthStateManager,
        private val authorizationService: AuthorizationService,
        private val crashlyticsExceptionReporter: ExceptionReporter
): ViewModel() {

    val redirectionAction = LiveEvent<ItmConnectRedirections>()

    private val disposable = CompositeDisposable()

    fun startDance() {
        disposable += manageAuthUseCase.updateServiceConfiguration()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .map(::getItmConnectIntent)
            .subscribe({
               redirectionAction.pushEvent(RequestCode(it))
            }, {
               crashlyticsExceptionReporter.reportException(ItmConnectNotFatalException())
               redirectionAction.pushEvent(Finish(ItmConnectActivity.FAIL_RESULT_CODE))
            })
    }

    fun handleItmConnectResponse(data: Intent) {
        val authorizationResponse = AuthorizationResponse.fromIntent(data)
        val authorizationException = AuthorizationException.fromIntent(data)


        authStateManager.updateAfterAuthorization(authorizationResponse, authorizationException)

        if (authorizationResponse != null) {
            authorizationService.performTokenRequest(
                    authorizationResponse.createTokenExchangeRequest()) { tokenResponse, tokenAuthorizationException ->

                authStateManager.updateAfterTokenResponse(tokenResponse, tokenAuthorizationException)
                if (tokenResponse != null) {
                    disposable += manageAuthUseCase.loadDataOnConnect()
                        .subscribeOn(ItmSchedulers.io())
                        .observeOn(ItmSchedulers.mainThread())
                        .subscribe({
                            redirectionAction.pushEvent(Finish(Activity.RESULT_OK))
                        }, {
                            redirectionAction.pushEvent(SignOut)

                        })
                } else {
                    redirectionAction.pushEvent(Finish(Activity.RESULT_CANCELED))
                }
            }
        } else {
            redirectionAction.pushEvent(Finish(Activity.RESULT_CANCELED))
        }
    }

    //================================================
    // Private
    //================================================

    private fun getItmConnectIntent(authServiceConfig: AuthServiceConfiguration): Intent {
        val authRequestBuilder = AuthorizationRequest.Builder(
                AuthorizationServiceConfiguration.fromJson(authServiceConfig.jsonValue),
                ManageAuthUseCase.AUTH_CLIENT_ID,
                ResponseTypeValues.CODE,
                Uri.parse(ManageAuthUseCase.AUTH_REDIRECT_URI)
        ).setScope("offline_access")
        val builder = authorizationService.createCustomTabsIntentBuilder()
        builder.setShowTitle(true)

        return authorizationService.getAuthorizationRequestIntent(authRequestBuilder.build(), builder.build())
    }


}

sealed class ItmConnectRedirections {
    class RequestCode(val intent: Intent): ItmConnectRedirections()
    class Finish(val resultCode: Int): ItmConnectRedirections()
    object SignOut: ItmConnectRedirections()
}

class ItmConnectViewModelFactory(
        private val manageAuthUseCase: ManageAuthUseCase,
        private val authStateManager: AuthStateManager,
        private val authorizationService: AuthorizationService,
        private val crashlyticsExceptionReporter: ExceptionReporter
): Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return ItmConnectViewModel(
                manageAuthUseCase,
                authStateManager,
                authorizationService,
                crashlyticsExceptionReporter) as T
    }
}