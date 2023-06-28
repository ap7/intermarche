package com.intermarche.moninter.ui.account.games.instant

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_INSTANT_GAME_CARD_CREATED
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_INSTANT_GAME_LOSE
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_INSTANT_GAME_NO_CARD_RESULT
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_INSTANT_GAME_PLAY_CARD
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_INSTANT_GAME_PLAY_CARD_NO_SESSIONS
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_INSTANT_GAME_PLAY_CARD_RESULT
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_INSTANT_GAME_PLAY_CARD_RESULT_NO_MORE
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_INSTANT_GAME_PLAY_NO_CARD
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_INSTANT_GAME_WIN
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.AccountAdvantagesUseCase
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.domain.games.GameSessionPlay
import com.intermarche.moninter.domain.games.GamesUseCase
import com.intermarche.moninter.domain.loyalty.CreateLoyaltyCardUseCase
import com.intermarche.moninter.domain.loyalty.LoyaltyTosData
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.account.signup.loyalty.LoyaltyCardChoicesDelegate
import com.intermarche.moninter.ui.account.signup.loyalty.LoyaltyCardChoicesDelegateImpl
import com.intermarche.moninter.ui.account.signup.loyalty.UiLoyaltyChoiceState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await

const val RECEIPT_LENGTH = 24

@Suppress("TooManyFunctions")
class InstantGameViewModel(
    private val useCase: GamesUseCase,
    private val loyaltyUseCase: CreateLoyaltyCardUseCase,
    private val advantagesUseCase: AccountAdvantagesUseCase,
    private val tagManager: TagManager,
    loyaltyChoicesDelegate: LoyaltyCardChoicesDelegate = LoyaltyCardChoicesDelegateImpl(),
    instantGameDelegate: InstantGameCardDelegate = InstantGameCardDelegateImpl(),
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel(),
    LoyaltyCardChoicesDelegate by loyaltyChoicesDelegate,
    InstantGameCardDelegate by instantGameDelegate {

    private val _instantGameCampaign = MutableStateFlow(InstantGameThemeUiState())
    val instantGameCampaign: StateFlow<InstantGameThemeUiState> = _instantGameCampaign

    private val _singleMsgEvent = MutableSharedFlow<Int>()
    val msgEvent: SharedFlow<Int> = _singleMsgEvent

    private val _instantGameUiState = MutableStateFlow(InstantGameUiState())
    val instantGameUiState: StateFlow<InstantGameUiState> = _instantGameUiState

    private val _urlRedirection = MutableSharedFlow<String>()
    val urlRedirection: SharedFlow<String> = _urlRedirection

    private val _customTabs = MutableSharedFlow<String>()
    val customTabs: SharedFlow<String> = _customTabs

    private var currentSession: GameSessionPlay? = null
    var tos: LoyaltyTosData? = null

    init {
        viewModelScope.launch(backgroundDispatcher) {
            getCampaignTheme()
            val hasCard = advantagesUseCase.getLoyaltyStatus().await() is LoyaltyStatus.Card
            _instantGameUiState.update {
                it.copy(
                    hasCard = hasCard,
                    type = if (hasCard) InstantGameType.CARD else InstantGameType.INPUT
                )
            }
            if (hasCard) {
                fetchSessionsFromCard()
                tagManager.tagScreenView(SCREEN_INSTANT_GAME_PLAY_CARD)
            } else {
                tagManager.tagScreenView(SCREEN_INSTANT_GAME_PLAY_NO_CARD)
            }
            observeState().collect {
                _instantGameUiState.update {
                    it.copy(
                        cardCreationValid = isLoyaltyChoicesValid(),
                        hideRewardCard = getSelectedChoice() != null
                    )
                }
            }
        }
    }

    private suspend fun getCampaignTheme() {
        _instantGameCampaign.update { it.copy(loading = true) }
        val campaign = useCase.getCampaign()
        if (campaign.isSuccess) {
            campaign.getOrNull()?.let { gameCampaign ->
                _instantGameCampaign.update {
                    InstantGameThemeUiState(
                        backgroundUrl = gameCampaign.backgroundImage,
                        logoUrl = gameCampaign.logo,
                        colorCode = Color(android.graphics.Color.parseColor(gameCampaign.colorCodeHex)),
                        prefix = gameCampaign.prefix,
                        description = gameCampaign.description,
                        suffix = gameCampaign.suffix,
                        dateFormatted = gameCampaign.offerValidityDates,
                        endDate = gameCampaign.offerEndDate,
                        branded = gameCampaign.brandedCampaign,
                        loading = false,
                        error = false
                    )
                }
            }
        } else {
            _instantGameCampaign.update { it.copy(loading = false, error = true) }
        }
    }

    fun updateReceiptNumber(value: String) {
        viewModelScope.launch(backgroundDispatcher) {
            _instantGameUiState.update {
                it.copy(
                    receiptInfos = InstantGameInputInfos(
                        value,
                        if (value.length == RECEIPT_LENGTH) InstantGameInputError.NONE else InstantGameInputError.SIZE
                    )
                )
            }
        }
    }

    fun sendReceiptNumber() {
        viewModelScope.launch(backgroundDispatcher) {
            _instantGameUiState.update { it.copy(playLoading = true) }
            val receipt = _instantGameUiState.value.receiptInfos
            val sessionRes = useCase.getSessionFromReceipt(receipt.receiptValue)
            if (sessionRes.isSuccess) {
                sessionRes.getOrNull()?.let { playSession(it.sessionId.toString()) }
            } else {
                _instantGameUiState.update {
                    it.copy(
                        receiptInfos = it.receiptInfos.copy(inputError = InstantGameInputError.API),
                        playLoading = false
                    )
                }
                sessionRes.exceptionOrNull()?.let {
                    CrashlyticsExceptionReporter.reportNotFatalException(
                        it,
                        "${this::class.java.simpleName}.sendReceiptNumber()"
                    )
                }
            }
        }
    }

    private fun fetchSessionsFromCard(firstFetch: Boolean = true) {
        viewModelScope.launch(backgroundDispatcher) {
            if (instantGameUiState.value.hasCard) {
                updateStateWithLoading()
                val sessionRes = useCase.getSessionFromCard()
                if (sessionRes.isSuccess) {
                    sessionRes.getOrNull()?.let { gameSessions ->
                        updateEndDate(instantGameCampaign.value.endDate)
                        updateSessions(gameSessions)
                        if (gameSessions.isEmpty() && firstFetch) {
                            tagManager.tagScreenView(
                                SCREEN_INSTANT_GAME_PLAY_CARD_NO_SESSIONS
                            )
                        }
                    }
                } else {
                    _instantGameUiState.update {
                        it.copy(
                            playError = true,
                            playLoading = false
                        )
                    }
                    sessionRes.exceptionOrNull()?.let {
                        CrashlyticsExceptionReporter.reportNotFatalException(
                            it,
                            "${this::class.java.simpleName}.fetchSessionsFromCard()"
                        )
                    }
                }
            }
        }
    }

    fun playSession(sessionId: String) {
        viewModelScope.launch(backgroundDispatcher) {
            _instantGameUiState.update { it.copy(playLoading = true) }
            val playRes = useCase.playFromReceipt(sessionId)
            if (playRes.isSuccess) {
                playRes.getOrNull()?.let {
                    _instantGameUiState.update {
                        it.copy(
                            receiptInfos = InstantGameInputInfos(),
                            playLoading = false
                        )
                    }
                    currentSession = it
                    _urlRedirection.emit(it.gameUrl)
                }
            } else {
                _instantGameUiState.update {
                    it.copy(
                        playError = true,
                        playLoading = false
                    )
                }
                playRes.exceptionOrNull()?.let {
                    CrashlyticsExceptionReporter.reportNotFatalException(
                        it,
                        "${this::class.java.simpleName}.playSession()"
                    )
                }
            }
        }
    }

    fun displayReward() {
        viewModelScope.launch(backgroundDispatcher) {
            currentSession?.let { result ->
                _instantGameUiState.update {
                    tagManager.tagContext.updateGameResultStatus(
                        if (result.winner)
                            SCREEN_INSTANT_GAME_WIN else SCREEN_INSTANT_GAME_LOSE
                    )
                    if (it.hasCard) {
                        if (getGameCardState().value.gameSessions.isNotEmpty()) {
                            tagManager.tagScreenView(SCREEN_INSTANT_GAME_PLAY_CARD_RESULT)
                        } else {
                            tagManager.tagScreenView(SCREEN_INSTANT_GAME_PLAY_CARD_RESULT_NO_MORE)
                        }
                    } else {
                        tagManager.tagScreenView(SCREEN_INSTANT_GAME_NO_CARD_RESULT)
                    }
                    it.copy(
                        winnerStatus = result.winner,
                        type = InstantGameType.REWARD,
                        backHandlerEnabled = true
                    )
                }
                fetchSessionsFromCard(false)
            }
        }
    }

    fun resetStep() {
        viewModelScope.launch(backgroundDispatcher) {
            _instantGameUiState.update {
                InstantGameUiState(
                    it.hasCard,
                    type = if (it.hasCard) InstantGameType.CARD else InstantGameType.INPUT
                )
            }
            currentSession = null
        }
    }

    fun createCard() {
        viewModelScope.launch(backgroundDispatcher) {
            when (val choice = getSelectedChoice()) {
                is UiLoyaltyChoiceState.AttachCardOption -> {
                    _instantGameUiState.update { it.copy(cardCreationValid = false) }
                    loyaltyUseCase.attachLoyaltyCard(
                        cardNumber = choice.cardNumber ?: "",
                        loyaltyTosData = tos?.let { listOf(it) } ?: emptyList()
                    ).onSuccess { cardCreated() }.onFailure {
                        _instantGameUiState.update { it.copy(cardCreationValid = true) }
                        _singleMsgEvent.emit(R.string.error_operation_failed)
                    }
                }

                is UiLoyaltyChoiceState.CardCreationOption -> {
                    _instantGameUiState.update { it.copy(cardCreationValid = false) }
                    loyaltyUseCase.createLoyaltyCard(tos?.let { listOf(it) } ?: emptyList())
                        .onSuccess { cardCreated() }.onFailure {
                            _instantGameUiState.update { it.copy(cardCreationValid = true) }
                            _singleMsgEvent.emit(R.string.error_operation_failed)
                        }
                }

                else -> {
                    _singleMsgEvent.emit(R.string.error_operation_failed)
                }
            }
        }
    }

    private fun cardCreated() {
        viewModelScope.launch(backgroundDispatcher) {
            resetSelectedChoice()
            fetchSessionsFromCard()
            tagManager.tagScreenView(SCREEN_INSTANT_GAME_CARD_CREATED)
            _instantGameUiState.update {
                it.copy(
                    type = InstantGameType.CARD_CREATED,
                    hasCard = true,
                    hideRewardCard = false
                )
            }
        }
    }

    fun getGamesRules() = viewModelScope.launch(backgroundDispatcher) {
        advantagesUseCase.getGamesRulesUrl().getOrNull()?.let { _customTabs.emit(it) }
    }

    fun getGamesHowToPlay() = viewModelScope.launch(backgroundDispatcher) {
        advantagesUseCase.getGamesHowToPlayUrl().getOrNull()?.let { _customTabs.emit(it) }
    }
}

class InstantGameViewModelFactory(
    val useCase: GamesUseCase,
    private val advantagesUseCase: AccountAdvantagesUseCase,
    private val loyaltyUseCase: CreateLoyaltyCardUseCase,
    private val tagManager: TagManager
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return InstantGameViewModel(useCase, loyaltyUseCase, advantagesUseCase, tagManager) as T
    }
}
