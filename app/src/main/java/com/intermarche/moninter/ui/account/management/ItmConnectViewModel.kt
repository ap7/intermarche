package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.cart.CheckCartBeforeAuthUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.tools.auth.AuthStateManager
import com.intermarche.moninter.tools.auth.ManageAuthUseCase
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.account.management.ItmConnectRedirections.Finish
import com.intermarche.moninter.ui.account.management.ItmConnectRedirections.RequestCode
import com.intermarche.moninter.ui.account.management.ItmConnectRedirections.SignOut
import com.intermarche.moninter.ui.account.management.ItmConnectUiState.LocalCartOptions.FUSION
import com.intermarche.moninter.ui.account.management.ItmConnectUiState.LocalCartOptions.KEEP_LOCAL
import com.intermarche.moninter.ui.account.management.ItmConnectUiState.LocalCartOptions.KEEP_REMOTE
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await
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
    private val crashlyticsExceptionReporter: ExceptionReporter,
    private val checkCartBeforeAuthUseCase: CheckCartBeforeAuthUseCase,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {
    private val _state: MutableStateFlow<ItmConnectUiState> = MutableStateFlow(
        ItmConnectUiState(
            options = listOf(
                FUSION to R.string.delete_local_cart_before_auth_cta_fusion,
                KEEP_LOCAL to R.string.delete_local_cart_before_auth_cta_local,
                KEEP_REMOTE to R.string.delete_local_cart_before_auth_cta_remote
            )
        )
    )

    val state: StateFlow<ItmConnectUiState> = _state

    val redirectionAction = LiveEvent<ItmConnectRedirections>()

    private val disposable = CompositeDisposable()

    fun checkLocalCart() = viewModelScope.launch {
        if (checkCartBeforeAuthUseCase.isLocalCartEmpty()) {
            startDance()
        } else {
            _state.update { it.copy(checkLocalCart = true) }
        }
    }

    fun onSelectOption(option: ItmConnectUiState.LocalCartOptions) {
        _state.update { it.copy(selectedLocalCartOption = option) }
    }

    fun onValidateLocalCartChoice() = viewModelScope.launch(backgroundDispatcher) {
        _state.update { it.copy(checkLocalCart = false) }

        when (_state.value.selectedLocalCartOption) {
            FUSION -> {}
            KEEP_LOCAL ->
                checkCartBeforeAuthUseCase.deleteRemoteCartAfterLogin()
            KEEP_REMOTE ->
                checkCartBeforeAuthUseCase.deleteLocalCartAndEvents().onErrorComplete().await()
        }
        startDance()
    }

    private fun startDance() {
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
                authorizationResponse.createTokenExchangeRequest()
            ) { tokenResponse, tokenAuthorizationException ->

                authStateManager.updateAfterTokenResponse(
                    tokenResponse,
                    tokenAuthorizationException
                )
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

    // ================================================
    // Private
    // ================================================

    private fun getItmConnectIntent(authServiceConfig: AuthorizationServiceConfiguration): Intent {
        val authRequestBuilder = AuthorizationRequest.Builder(
            authServiceConfig,
            ManageAuthUseCase.AUTH_CLIENT_ID,
            ResponseTypeValues.CODE,
            Uri.parse(ManageAuthUseCase.AUTH_REDIRECT_URI)
        ).setScope("offline_access")
        val builder = authorizationService.createCustomTabsIntentBuilder()
        builder.setShowTitle(true)

        return authorizationService.getAuthorizationRequestIntent(
            authRequestBuilder.build(),
            builder.build()
        )
    }
}

sealed class ItmConnectRedirections {
    class RequestCode(val intent: Intent) : ItmConnectRedirections()
    class Finish(val resultCode: Int) : ItmConnectRedirections()
    object SignOut : ItmConnectRedirections()
}

data class ItmConnectUiState(
    val checkLocalCart: Boolean = false,
    val options: List<Pair<LocalCartOptions, Int>> = emptyList(),
    val selectedLocalCartOption: LocalCartOptions = FUSION
) {
    enum class LocalCartOptions { FUSION, KEEP_LOCAL, KEEP_REMOTE }
}

class ItmConnectViewModelFactory(
    private val manageAuthUseCase: ManageAuthUseCase,
    private val authStateManager: AuthStateManager,
    private val authorizationService: AuthorizationService,
    private val crashlyticsExceptionReporter: ExceptionReporter,
    private val checkCartBeforeAuthUseCase: CheckCartBeforeAuthUseCase,
) : Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ItmConnectViewModel(
            manageAuthUseCase,
            authStateManager,
            authorizationService,
            crashlyticsExceptionReporter,
            checkCartBeforeAuthUseCase
        ) as T
    }
}
