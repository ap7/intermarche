package com.intermarche.moninter.ui.account.games

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_WINNING_CHALLENGES
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.AccountAdvantagesUseCase
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.domain.games.GamesUseCase
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await

class GamesHubViewModel(
    val useCase: AccountAdvantagesUseCase,
    val gamesUseCase: GamesUseCase,
    val tagManager: TagManager,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _hubUiState = MutableStateFlow(GamesHubUiState())
    val hubUiState: StateFlow<GamesHubUiState> = _hubUiState

    private val _urlRedirection = MutableSharedFlow<Pair<String, String>>()
    val urlRedirection: SharedFlow<Pair<String, String>> = _urlRedirection

    private val _signedOutRedirection = MutableSharedFlow<Boolean>()
    val signedOutRedirection: SharedFlow<Boolean> = _signedOutRedirection

    private val _gameRedirection = MutableSharedFlow<GameHubEntry>()
    val gameRedirection: SharedFlow<GameHubEntry> = _gameRedirection

    var loyaltyStatus: LoyaltyStatus = LoyaltyStatus.None

    fun getLoyaltyStatus(redirection: GameHubEntry? = null) {
        viewModelScope.launch(backgroundDispatcher) {
            kotlin.runCatching {
                loyaltyStatus = useCase.getLoyaltyStatus(true).await()
                if (loyaltyStatus == LoyaltyStatus.SignedOut) _signedOutRedirection.emit(true)
            }.onFailure {
                _signedOutRedirection.emit(true)
            }
            updateGamesAvailable()
            redirection?.let {
                _gameRedirection.emit(it)
            }
        }
    }

    private fun updateGamesAvailable(challengesLoading: Boolean = false) {
        viewModelScope.launch(backgroundDispatcher) {
            val listGames = arrayListOf(
                GameHubEntryUiState(GameHubEntry.CHALLENGES, challengesLoading),
                GameHubEntryUiState(GameHubEntry.BIG_GAMES)
            )
            if (FeatureFlippingConfig.isGameInstantEnabled() && gamesUseCase.getCampaign().isSuccess) {
                listGames.add(0, GameHubEntryUiState(GameHubEntry.INSTANT))
            }
            _hubUiState.update {
                it.copy(listGames = listGames)
            }
        }
    }

    fun getWinningChallenges(dateInstall: String) {
        tagManager.tagWiningChallengesClicked()
        viewModelScope.launch(backgroundDispatcher) {
            updateGamesAvailable(true)
            useCase.getWinningChallengesUrl(dateInstall).onSuccess {
                _urlRedirection.emit(Pair(it, SCREEN_WINNING_CHALLENGES))
                updateGamesAvailable(false)
            }.onFailure {
                updateGamesAvailable(false)
            }
        }
    }
}

class GamesHubViewModelFactory(
    val useCase: AccountAdvantagesUseCase,
    val gamesUseCase: GamesUseCase,
    val tagManager: TagManager
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return GamesHubViewModel(useCase, gamesUseCase, tagManager) as T
    }
}
