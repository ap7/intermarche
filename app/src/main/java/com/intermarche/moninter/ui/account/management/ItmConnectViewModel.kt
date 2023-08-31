package com.intermarche.moninter.ui.account.management

import android.content.Intent
import android.net.Uri
import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.intermarche.moninter.BackgroundDispatcher
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.data.network.account.management.AccountNotFoundException
import com.intermarche.moninter.domain.NetworkUnavailableException
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.TechnicalException
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.ManageAuthSuccessUseCase
import com.intermarche.moninter.domain.cart.MergeCartsOnAuthUseCase
import com.intermarche.moninter.domain.cart.MergeCartsOnAuthUseCase.MergeOptions
import com.intermarche.moninter.domain.cart.MergeCartsOnAuthUseCase.MergeOptions.FUSION
import com.intermarche.moninter.domain.cart.MergeCartsOnAuthUseCase.MergeOptions.KEEP_LOCAL
import com.intermarche.moninter.domain.cart.MergeCartsOnAuthUseCase.MergeOptions.KEEP_REMOTE
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserShouldChooseBetween
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.isPtFlavor
import com.intermarche.moninter.tools.auth.AuthStateManager
import com.intermarche.moninter.tools.auth.ManageAuthUseCase
import com.intermarche.moninter.tools.auth.ManageAuthUseCase.Companion.AUTH_CLIENT_ID
import com.intermarche.moninter.tools.auth.ManageAuthUseCase.Companion.AUTH_CLIENT_ID_FOR_REALM_CUSTOMERS
import com.intermarche.moninter.tools.auth.ManageAuthUseCase.Companion.ITM_CONNECT_SCOPE
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.account.management.ItmConnectActivity.Companion.LOGIN_PROVIDER_KEY
import com.intermarche.moninter.ui.designsystem.utils.DialogUIState
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.quantityStringRes
import com.intermarche.moninter.ui.shared.entities.parcelable
import com.intermarche.moninter.ui.splash.view.LoginProvider
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.runSuspendCatching
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await
import kotlinx.coroutines.withContext
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationRequest
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.AuthorizationService
import net.openid.appauth.AuthorizationServiceConfiguration
import net.openid.appauth.ResponseTypeValues

@Suppress("TooManyFunctions", "LongParameterList")
class ItmConnectViewModel(
    private val manageAuthUseCase: ManageAuthUseCase,
    private val authStateManager: AuthStateManager,
    private val authorizationService: AuthorizationService,
    private val crashlyticsExceptionReporter: ExceptionReporter,
    private val mergeCartsOnAuthUseCase: MergeCartsOnAuthUseCase,
    private val manageAuthSuccessUseCase: ManageAuthSuccessUseCase,
    private val loginProvider: LoginProvider,
    private val onlinePreferences: OnlinePreferences,
    private val tagManager: TagManager,
    private val userStoreManager: UserStoresManager,
    @BackgroundDispatcher private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    private val _state: MutableStateFlow<ItmConnectUiState> = MutableStateFlow(
        ItmConnectUiState(),
    )

    val state: StateFlow<ItmConnectUiState> = _state

    private var fetchedAccount: Account? = null

    sealed class SingleEvent {
        class LaunchChromeCustomTabFromIntent(val intent: Intent) : SingleEvent()
        object GoToStoreLoc : SingleEvent()
        object GoToAccountIncompleteFlow : SingleEvent()
        object FinishWithSuccess : SingleEvent()
        object FinishWithFailure : SingleEvent()
        object FinishWithCanceled : SingleEvent()
        class ChooseStore(val storeStatus: StoreStatus) : SingleEvent()
    }

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    @Deprecated("Replace with startDance when FF isAnonymousCartEnable")
    fun checkLocalCart() = viewModelScope.launch {
        if (FeatureFlippingConfig.isAnonymousCartEnabled() ||
            mergeCartsOnAuthUseCase.isLocalCartEmpty()
        ) {
            startDance()
        } else {
            _state.update {
                it.copy(
                    selectedLocalCartOption = FUSION,
                    isLegacyMergeCarts = true,
                    checkLocalCart = true,
                    options = listOf(
                        ItmConnectUiState.MergeCartOption(
                            type = FUSION,
                            label = R.string.delete_local_cart_before_auth_cta_fusion,
                        ),
                        ItmConnectUiState.MergeCartOption(
                            type = KEEP_LOCAL,
                            label = R.string.delete_local_cart_before_auth_cta_local,
                        ),
                        ItmConnectUiState.MergeCartOption(
                            type = KEEP_REMOTE,
                            label = R.string.delete_local_cart_before_auth_cta_remote,
                        ),
                    ),
                )
            }
        }
    }

    suspend fun getEndSessionUrl() = withContext(backgroundDispatcher) {
        authStateManager.getEndSessionUrl()
    }

    fun onSelectOption(option: MergeOptions) {
        _state.update { it.copy(selectedLocalCartOption = option) }
    }

    fun onValidateLocalCartChoice() = viewModelScope.launch(backgroundDispatcher) {
        tagManager.tagMergeCartsOption(_state.value.selectedLocalCartOption)

        if (FeatureFlippingConfig.isAnonymousCartEnabled()) {
            _state.update {
                it.copy(
                    checkLocalCart = false,
                    isLoading = true,
                )
            }
            when (_state.value.selectedLocalCartOption) {
                FUSION -> mergeCartsOnAuthUseCase.keepAllCarts()
                KEEP_LOCAL -> mergeCartsOnAuthUseCase.continueWithAnonymousCart()
                KEEP_REMOTE -> mergeCartsOnAuthUseCase.continueWithConnectedCart()
            }
            manageAuthSuccess()
        } else {
            _state.update { it.copy(checkLocalCart = false) }
            when (_state.value.selectedLocalCartOption) {
                FUSION -> {}
                KEEP_LOCAL -> mergeCartsOnAuthUseCase.deleteRemoteCartAfterLogin()
                KEEP_REMOTE -> mergeCartsOnAuthUseCase.deleteLocalCartAndEvents().onErrorComplete()
                    .await()
            }
            startDance()
        }
    }

    private fun startDance() = viewModelScope.launch(backgroundDispatcher) {
        _state.update { it.copy(isLoading = true) }

        runSuspendCatching {
            val authConfig = manageAuthUseCase.updateServiceConfiguration()
            val intent = getItmConnectIntent(authConfig)
            _state.update { state ->
                state.copy(
                    isLoading = false,
                    error = null,
                )
            }
            _singleEvent.emit(SingleEvent.LaunchChromeCustomTabFromIntent(intent))
        }.onFailure { throwable ->
            crashlyticsExceptionReporter.reportException(ItmConnectConfigException(throwable))
            _state.update { state ->
                state.copy(
                    isLoading = false,
                    error = prepareErrorDialogUiState(
                        message = throwable.toCommonErrorStringRes(
                            specificMessageRes = R.string.error_tech_message,
                        ),
                    ),
                )
            }
        }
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
                        authorizationException?.cause,
                    ),
                )
            }
            _state.update {
                it.copy(
                    error = prepareErrorDialogUiState(
                        message = (
                            authorizationException?.toItmError()
                                ?: TechnicalException()
                            ).toCommonErrorStringRes(),
                    ),
                )
            }
        }
    }

    private fun fetchFirstTokenAfterLogin(authorizationResponse: AuthorizationResponse) {
        _state.update {
            it.copy(
                isLoading = true,
                error = null,
            )
        }
        authorizationService.performTokenRequest(
            authorizationResponse.createTokenExchangeRequest(),
        ) { tokenResponse, tokenAuthorizationException ->
            authStateManager.updateAfterTokenResponse(
                tokenResponse,
                tokenAuthorizationException,
            )
            if (tokenResponse != null) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = null,
                    )
                }
                fetchAccount()
            } else {
                kotlin.runCatching {
                    crashlyticsExceptionReporter.reportException(
                        ItmConnectFetchTokenAfterLoginException(
                            tokenAuthorizationException?.cause,
                        ),
                    )
                }
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = prepareErrorDialogUiState(
                            message = (
                                tokenAuthorizationException?.toItmError()
                                    ?: TechnicalException()
                                ).toCommonErrorStringRes(),
                            onRetry = {
                                fetchFirstTokenAfterLogin(authorizationResponse)
                            },
                        ),
                    )
                }
            }
        }
    }

    private fun fetchAccount() {
        viewModelScope.launch(backgroundDispatcher) {
            _state.update {
                it.copy(
                    isLoading = true,
                    error = null,
                )
            }

            runSuspendCatching {
                manageAuthUseCase.loadDataOnConnect().await()
            }.mapCatching {
                fetchedAccount = it
                handleStores()
            }.onSuccess {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = null,
                    )
                }
            }.onFailure { throwable ->
                crashlyticsExceptionReporter.reportException(FetchAccountFailAfterLogin(throwable))

                if (throwable is AccountNotFoundException) {
                    _state.update { state ->
                        state.copy(
                            isLoading = false,
                            error = null,
                            showAccountBlockedDialog = true,
                        )
                    }
                } else {
                    _state.update { state ->
                        state.copy(
                            isLoading = false,
                            error = prepareErrorDialogUiState(
                                message = throwable.toCommonErrorStringRes(
                                    specificMessageRes = R.string.error_tech_message,
                                ),
                                onRetry = ::fetchAccount,
                            ),
                            showAccountBlockedDialog = false,
                        )
                    }
                }
            }
        }
    }

    private suspend fun handleStores() {
        runSuspendCatching {
            userStoreManager.getStoreOrError().await()
        }.onSuccess {
            manageCarts()
        }.onFailure {
            if (it is StoreStatusException && it.storeStatus is UserShouldChooseBetween) {
                _singleEvent.emit(SingleEvent.ChooseStore(it.storeStatus))
            } else {
                manageAuthSuccess()
            }
        }
    }

    suspend fun manageCarts() {
        withContext(backgroundDispatcher) {
            if (FeatureFlippingConfig.isAnonymousCartEnabled()) {
                handleCarts()
            } else {
                mergeCartsOnAuthUseCase.syncCarts()
                manageAuthSuccess()
            }
        }
    }

    private suspend fun manageAuthSuccess() {
        withContext(backgroundDispatcher) {
            fetchedAccount?.let {
                tagAuthProvider()
                when (manageAuthSuccessUseCase.execute(it)) {
                    ManageAuthSuccessUseCase.Action.FinishWithSuccess ->
                        _singleEvent.emit(SingleEvent.FinishWithSuccess)

                    is ManageAuthSuccessUseCase.Action.ShouldChooseStore ->
                        _singleEvent.emit(SingleEvent.GoToStoreLoc)

                    is ManageAuthSuccessUseCase.Action.ShouldShowAccountIncompleteFlow ->
                        _singleEvent.emit(SingleEvent.GoToAccountIncompleteFlow)
                }
            }
        }
    }

    private suspend fun tagAuthProvider() {
        tagManager.tagContext.updateUserProvider(
            loginProvider.trackingLabel,
        )
        onlinePreferences.saveAuthProvider(loginProvider.trackingLabel)
    }

    private suspend fun handleCarts() {
        mergeCartsOnAuthUseCase.shouldAskForMergeChoice()?.let { mergeInfos ->
            _state.update {
                it.copy(
                    selectedLocalCartOption = KEEP_LOCAL,
                    isLegacyMergeCarts = false,
                    checkLocalCart = true,
                    options = listOf(
                        ItmConnectUiState.MergeCartOption(
                            type = KEEP_LOCAL,
                            label = R.string.merge_carts_on_auth_cta_local,
                            details = quantityStringRes(
                                R.plurals.merge_carts_on_auth_carts_details,
                                mergeInfos.anonymousCartsItemsCount,
                                mergeInfos.anonymousCartsItemsCount,
                                PriceFormatter.format(price = mergeInfos.anonymousCartsAmount),
                            ),
                        ),
                        ItmConnectUiState.MergeCartOption(
                            type = KEEP_REMOTE,
                            label = R.string.merge_carts_on_auth_cta_remote,
                            details = quantityStringRes(
                                R.plurals.merge_carts_on_auth_carts_details,
                                mergeInfos.connectedCartsItemsCount,
                                mergeInfos.connectedCartsItemsCount,
                                PriceFormatter.format(price = mergeInfos.connectedCartsAmount),
                            ),
                        ),
                        ItmConnectUiState.MergeCartOption(
                            type = FUSION,
                            label = R.string.merge_carts_on_auth_cta_fusion,
                        ),
                    ),
                )
            }
        } ?: run { manageAuthSuccess() }
    }

    fun showGlobalTechnicalError() {
        _state.update {
            it.copy(
                error = prepareErrorDialogUiState(
                    message = TechnicalException().toCommonErrorStringRes(),
                ),
            )
        }
    }

    // ================================================
    // Private
    // ================================================

    private suspend fun getItmConnectIntent(
        authServiceConfig: AuthorizationServiceConfiguration,
    ): Intent {
        return withContext(Dispatchers.Main) {
            val authRequestBuilder = AuthorizationRequest.Builder(
                authServiceConfig,
                getClientId(),
                ResponseTypeValues.CODE,
                Uri.parse(ManageAuthUseCase.AUTH_REDIRECT_URI),
            ).apply {
                setScope(ITM_CONNECT_SCOPE)
                val providerParam = when (loginProvider) {
                    is LoginProvider.Apple -> ManageAuthUseCase.CONNECT_WITH_APPLE_PARAM
                    is LoginProvider.Google -> ManageAuthUseCase.CONNECT_WITH_GOOGLE_PARAM
                    is LoginProvider.ITM -> null
                }
                providerParam?.let {
                    setAdditionalParameters(
                        mapOf(
                            ManageAuthUseCase.CONNECT_WITH_PROVIDER_PARAM_KEY
                                to it,
                        ),
                    )
                }
            }
            val builder = authorizationService.createCustomTabsIntentBuilder()
            builder.setShowTitle(true)

            authorizationService.getAuthorizationRequestIntent(
                authRequestBuilder.build(),
                builder.build(),
            )
        }
    }

    private fun getClientId(): String {
        return if (isPtFlavor() || FeatureFlippingConfig.isRealmCustomersEnabled()) {
            AUTH_CLIENT_ID_FOR_REALM_CUSTOMERS
        } else {
            AUTH_CLIENT_ID
        }
    }

    private fun finishWithFailure() = viewModelScope.launch {
        _singleEvent.emit(SingleEvent.FinishWithFailure)
    }

    private fun prepareErrorDialogUiState(
        message: Int,
        onRetry: (() -> Unit)? = null,
    ): DialogUIState {
        return onRetry?.let {
            DialogUIState(
                titleRes = R.string.error_title,
                messageRes = message,
                primaryActionLabelRes = R.string.retry,
                primaryAction = it,
                secondaryActionLabelRes = R.string.quitter,
                secondaryAction = ::finishWithFailure,
            )
        } ?: DialogUIState(
            titleRes = R.string.error_title,
            messageRes = message,
            primaryActionLabelRes = R.string.quitter,
            primaryAction = ::finishWithFailure,
        )
    }
}

fun AuthorizationException.toItmError(): Exception = when (this) {
    AuthorizationException.GeneralErrors.NETWORK_ERROR -> NetworkUnavailableException(
        this.message ?: "",
    )

    else -> TechnicalException()
}

data class ItmConnectUiState(
    val isLoading: Boolean = false,
    val error: DialogUIState? = null,
    val checkLocalCart: Boolean = false,
    val options: List<MergeCartOption> = emptyList(),
    val selectedLocalCartOption: MergeCartsOnAuthUseCase.MergeOptions = FUSION,
    val showAccountBlockedDialog: Boolean = false,
    @Deprecated("Delete with FF isAnonymousCartEnabled") val isLegacyMergeCarts: Boolean = true,
) {
    data class MergeCartOption(
        val type: MergeCartsOnAuthUseCase.MergeOptions,
        val label: Int,
        val details: LabelHolder? = null,
    )
}

@Suppress("LongParameterList")
class ItmConnectViewModelFactory(
    private val manageAuthUseCase: ManageAuthUseCase,
    private val authStateManager: AuthStateManager,
    private val authorizationService: AuthorizationService,
    private val crashlyticsExceptionReporter: ExceptionReporter,
    private val mergeCartsOnAuthUseCase: MergeCartsOnAuthUseCase,
    private val manageAuthSuccessUseCase: ManageAuthSuccessUseCase,
    private val onlinePreferences: OnlinePreferences,
    private val userStoreManager: UserStoresManager,
    private val tagManager: TagManager,
) : Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return ItmConnectViewModel(
            manageAuthUseCase,
            authStateManager,
            authorizationService,
            crashlyticsExceptionReporter,
            mergeCartsOnAuthUseCase,
            manageAuthSuccessUseCase,
            onlinePreferences = onlinePreferences,
            loginProvider = extras[DEFAULT_ARGS_KEY]
                ?.parcelable(LOGIN_PROVIDER_KEY) ?: LoginProvider.ITM(),
            tagManager = tagManager,
            userStoreManager = userStoreManager,
        ) as T
    }
}
