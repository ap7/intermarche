package com.intermarche.moninter.ui.account.games

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.AccountAdvantagesUseCase
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GamesHubViewModel(
    val useCase: AccountAdvantagesUseCase,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _hubUiState = MutableStateFlow(GamesHubUiState())
    val hubUiState: StateFlow<GamesHubUiState> = _hubUiState

    private val _urlRedirection = MutableSharedFlow<String>()
    val urlRedirection: SharedFlow<String> = _urlRedirection

    init {
        updateGamesAvailable()
    }

    private fun updateGamesAvailable(challengesLoading: Boolean = false) {
        viewModelScope.launch(backgroundDispatcher) {
            val listGames = arrayListOf(
                GameHubEntryUiState(GameHubEntry.CHALLENGES, challengesLoading),
                GameHubEntryUiState(GameHubEntry.BIG_GAMES)
            )
            if (FeatureFlippingConfig.isGameInstantEnabled()) {
                listGames.add(0, GameHubEntryUiState(GameHubEntry.INSTANT))
            }
            _hubUiState.update {
                it.copy(listGames = listGames)
            }
        }
    }

    fun getWinningChallenges() {
        viewModelScope.launch(backgroundDispatcher) {
            updateGamesAvailable(true)
            useCase.getWinningChallengesUrl().onSuccess {
                _urlRedirection.emit(it)
                updateGamesAvailable(false)
            }.onFailure {
                updateGamesAvailable(false)
            }
        }
    }
}

class GamesHubViewModelFactory(val useCase: AccountAdvantagesUseCase) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return GamesHubViewModel(useCase) as T
    }
}
