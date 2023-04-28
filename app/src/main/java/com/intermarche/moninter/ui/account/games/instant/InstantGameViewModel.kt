package com.intermarche.moninter.ui.account.games.instant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.games.GameSession
import com.intermarche.moninter.domain.games.GameSessionPlay
import com.intermarche.moninter.domain.games.GamesUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val RECEIPT_LENGTH = 24

class InstantGameViewModel(
    useCase: GamesUseCase,
    @BackgroundDispatcher
    backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : BaseInstantGameViewModel(useCase, backgroundDispatcher) {

    private val _instantGameUiState = MutableStateFlow(InstantGameUiState())
    val instantGameUiState: StateFlow<InstantGameUiState> = _instantGameUiState

    private val _urlRedirection = MutableSharedFlow<String>()
    val urlRedirection: SharedFlow<String> = _urlRedirection

    private var currentSession: GameSessionPlay? = null

    fun updateReceiptNumber(value: String) {
        viewModelScope.launch(backgroundDispatcher) {
            _instantGameUiState.update {
                it.copy(receiptInfos = Pair(value, value.length == RECEIPT_LENGTH))
            }
        }
    }

    fun sendReceiptNumber() {
        viewModelScope.launch(backgroundDispatcher) {
            val receipt = _instantGameUiState.value.receiptInfos
            val sessionRes = useCase.getSessionFromReceipt(receipt.first)
            if (sessionRes.isSuccess) {
                sessionRes.getOrNull()?.let { playSession(it) }
            } else {
                singleMsgEvent.emit(R.string.error_operation_failed)
            }
        }
    }

    private suspend fun playSession(session: GameSession) {
        viewModelScope.launch(backgroundDispatcher) {
            val sessionId = session.sessionId.toString()
            val playRes = useCase.playFromReceipt(sessionId)
            if (playRes.isSuccess) {
                playRes.getOrNull()?.let {
                    _instantGameUiState.update {
                        it.copy(
                            receiptInfos = Pair("", false)
                        )
                    }
                    currentSession = it
                    _urlRedirection.emit(it.gameUrl)
                }
            } else {
                singleMsgEvent.emit(R.string.error_operation_failed)
            }
        }
    }

    fun displayReward() {
        viewModelScope.launch(backgroundDispatcher) {
            currentSession?.let { result ->
                _instantGameUiState.update {
                    it.copy(
                        type = if (result.winner == 1) InstantGameType.REWARD_WIN
                        else InstantGameType.REWARD_LOSE,
                        backHandlerEnabled = true
                    )
                }
            }
        }
    }

    fun resetStep() {
        viewModelScope.launch(backgroundDispatcher) {
            _instantGameUiState.update {
                it.copy(
                    type = InstantGameType.NO_CARD,
                    backHandlerEnabled = false,
                    receiptInfos = Pair("", false)
                )
            }
        }
    }

    fun goBack() {
        // For now only reset, additional screens will handle back differently
        resetStep()
    }
}

class InstantGameViewModelFactory(
    val useCase: GamesUseCase
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return InstantGameViewModel(useCase) as T
    }
}
