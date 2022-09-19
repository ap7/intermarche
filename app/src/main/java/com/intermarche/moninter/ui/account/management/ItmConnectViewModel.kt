package com.intermarche.moninter.ui.account.management

import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.data.network.account.management.AccountNotFoundException
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.NetworkUnavailableException
import com.intermarche.moninter.domain.TechnicalException
import com.intermarche.moninter.domain.cart.CheckCartBeforeAuthUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.tools.auth.AuthStateManager
import com.intermarche.moninter.tools.auth.ManageAuthUseCase
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.account.management.ItmConnectRedirections.FinishWithSuccess
import com.intermarche.moninter.ui.account.management.ItmConnectRedirections.LaunchChromeCustomTabFromIntent
import com.intermarche.moninter.ui.account.management.ItmConnectUiState.LocalCartOptions.FUSION
import com.intermarche.moninter.ui.account.management.ItmConnectUiState.LocalCartOptions.KEEP_LOCAL
import com.intermarche.moninter.ui.account.management.ItmConnectUiState.LocalCartOptions.KEEP_REMOTE
import com.intermarche.moninter.ui.shared.entities.DialogUIState
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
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

    private val _redirectionAction = LiveEvent<ItmConnectRedirections>()
    val redirectionAction = _redirectionAction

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
        _state.update { it.copy(isLoading = true) }
        disposable += manageAuthUseCase.updateServiceConfiguration()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .map(::getItmConnectIntent)
            .subscribe({
                _state.update { state ->
                    state.copy(
                        isLoading = false,
                        error = null
                    )
                }
                _redirectionAction.pushEvent(LaunchChromeCustomTabFromIntent(it))
            }, { throwable ->
                kotlin.runCatching {
                    crashlyticsExceptionReporter.reportException(
                        ItmConnectConfigException(throwable)
                    )
                }
                _state.update { state ->
                    state.copy(
                        isLoading = false,
                        error = prepareErrorDialogUiState(
                            message = throwable.toCommonErrorStringRes(
                                specificMessageRes = R.string.error_tech_message
                            )
                        )
                    )
                }
            })
    }

    fun handleItmConnectResponse(data: Intent) {
        val authorizationResponse = AuthorizationResponse.fromIntent(data)
        val authorizationException = AuthorizationException.fromIntent(data)

        authStateManager.updateAfterAuthorization(authorizationResponse, authorizationException)

        authorizationResponse?.let { response ->
            fetchFirstTokenAfterLogin(response)
        } ?: kotlin.run {
            kotlin.runCatching {
                crashlyticsExceptionReporter.reportException(
                    ItmConnectAuthenticationException(
                        authorizationException?.cause
                    )
                )
            }
            _state.update {
                it.copy(
                    error = prepareErrorDialogUiState(
                        message = (
                            authorizationException
                                ?.toItmError() ?: TechnicalException()
                            ).toCommonErrorStringRes()
                    )
                )
            }
        }
    }

    private fun fetchFirstTokenAfterLogin(authorizationResponse: AuthorizationResponse) {
        _state.update {
            it.copy(
                isLoading = true,
                error = null
            )
        }
        authorizationService.performTokenRequest(
            authorizationResponse.createTokenExchangeRequest()
        ) { tokenResponse, tokenAuthorizationException ->
            authStateManager.updateAfterTokenResponse(
                tokenResponse,
                tokenAuthorizationException
            )
            if (tokenResponse != null) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = null
                    )
                }
                fetchAccount()
            } else {
                kotlin.runCatching {
                    crashlyticsExceptionReporter.reportException(
                        ItmConnectFetchTokenAfterLoginException(
                            tokenAuthorizationException?.cause
                        )
                    )
                }
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = prepareErrorDialogUiState(
                            message = (
                                tokenAuthorizationException
                                    ?.toItmError() ?: TechnicalException()
                                ).toCommonErrorStringRes(),
                            onRetry = {
                                fetchFirstTokenAfterLogin(authorizationResponse)
                            }
                        )
                    )
                }
            }
        }
    }

    private fun fetchAccount() {
        _state.update {
            it.copy(
                isLoading = true,
                error = null
            )
        }
        disposable += manageAuthUseCase.loadDataOnConnect()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(
                {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = null
                        )
                    }
                    _redirectionAction.pushEvent(FinishWithSuccess)
                },
                { throwable ->
                    kotlin.runCatching {
                        crashlyticsExceptionReporter
                            .reportException(FetchAccountFailAfterLogin(throwable))
                    }

                    if (throwable is AccountNotFoundException) {
                        _state.update { state ->
                            state.copy(
                                isLoading = false,
                                error = null,
                                showAccountBlockedDialog = true
                            )
                        }
                    } else {
                        _state.update { state ->
                            state.copy(
                                isLoading = false,
                                error = prepareErrorDialogUiState(
                                    message = throwable.toCommonErrorStringRes(
                                        specificMessageRes = R.string.error_tech_message
                                    ),
                                    onRetry = {
                                        fetchAccount()
                                    }
                                ),
                                showAccountBlockedDialog = false
                            )
                        }
                    }
                }
            )
    }

    fun showGlobalTechnicalError() {
        _state.update {
            it.copy(
                error = prepareErrorDialogUiState(
                    message = TechnicalException().toCommonErrorStringRes()
                )
            )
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

    private fun prepareErrorDialogUiState(message: Int, onRetry: (() -> Unit)? = null):
        DialogUIState {
        return onRetry?.let {
            DialogUIState(
                titleRes = R.string.error_title,
                messageRes = message,
                primaryActionLabelRes = R.string.retry,
                primaryAction = {
                    it.invoke()
                },
                secondaryActionLabelRes = R.string.quitter,
                secondaryAction = {
                    _redirectionAction.pushEvent(
                        ItmConnectRedirections.FinishWithFailure
                    )
                }
            )
        } ?: DialogUIState(
            titleRes = R.string.error_title,
            messageRes = message,
            primaryActionLabelRes = R.string.quitter,
            primaryAction = {
                _redirectionAction.pushEvent(
                    ItmConnectRedirections.FinishWithFailure
                )
            }
        )
    }
}

fun AuthorizationException.toItmError(): Exception = when (this) {
    AuthorizationException.GeneralErrors.NETWORK_ERROR -> NetworkUnavailableException(
        this.message ?: ""
    )
    else -> TechnicalException()
}

sealed class ItmConnectRedirections {
    class LaunchChromeCustomTabFromIntent(val intent: Intent) : ItmConnectRedirections()
    object FinishWithSuccess : ItmConnectRedirections()
    object FinishWithFailure : ItmConnectRedirections()
    object FinishWithCanceled : ItmConnectRedirections()
}

data class ItmConnectUiState(
    val isLoading: Boolean = false,
    val error: DialogUIState? = null,
    val checkLocalCart: Boolean = false,
    val options: List<Pair<LocalCartOptions, Int>> = emptyList(),
    val selectedLocalCartOption: LocalCartOptions = FUSION,
    val showAccountBlockedDialog: Boolean = false
) {
    enum class LocalCartOptions { FUSION, KEEP_LOCAL, KEEP_REMOTE }
}

class ItmConnectViewModelFactory(
    private val manageAuthUseCase: ManageAuthUseCase,
    private val authStateManager: AuthStateManager,
    private val authorizationService: AuthorizationService,
    private val crashlyticsExceptionReporter: ExceptionReporter,
    private val checkCartBeforeAuthUseCase: CheckCartBeforeAuthUseCase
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
