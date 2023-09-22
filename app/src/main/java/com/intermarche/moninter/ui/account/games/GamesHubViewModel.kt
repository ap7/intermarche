package com.intermarche.moninter.ui.account.games

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.BackgroundDispatcher
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.SCREEN_WINNING_CHALLENGES
import com.intermarche.moninter.core.analytics.TagManager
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
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _hubUiState = MutableStateFlow(GamesHubUiState())
    val hubUiState: StateFlow<GamesHubUiState> = _hubUiState

    private val _urlRedirection = MutableSharedFlow<UrlRedirectionData>()
    val urlRedirection: SharedFlow<UrlRedirectionData> = _urlRedirection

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

    private fun updateGamesAvailable(
        challengesLoading: Boolean = false,
        instantWinning: Boolean = false,
    ) {
        viewModelScope.launch(backgroundDispatcher) {
            val listGames = arrayListOf(
                GameHubEntryUiState(GameHubEntry.CHALLENGES, challengesLoading),
                GameHubEntryUiState(GameHubEntry.BIG_GAMES),
            )
            if (FeatureFlippingConfig.isGameInstantEnabled() && gamesUseCase.getCampaign().isSuccess) {
                listGames.add(0, GameHubEntryUiState(GameHubEntry.INSTANT))
            }
            if (FeatureFlippingConfig.isInstantWinningEnabled() && loyaltyStatus is LoyaltyStatus.Card) {
                listGames.add(GameHubEntryUiState(GameHubEntry.INSTANT_WINNING, instantWinning))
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
                _urlRedirection.emit(
                    UrlRedirectionData(
                        it,
                        R.string.games_challenges_title,
                        SCREEN_WINNING_CHALLENGES,
                    ),
                )
                updateGamesAvailable(false)
            }.onFailure {
                updateGamesAvailable(false)
            }
        }
    }

    fun getInstantWinAppUrl() {
        viewModelScope.launch(backgroundDispatcher) {
            updateGamesAvailable(instantWinning = true)
            useCase.getInstantWinAppUrl().onSuccess {
                _urlRedirection.emit(
                    UrlRedirectionData(
                        it,
                        R.string.games_instant_win_title,
                        null,
                    ),
                )
                updateGamesAvailable(instantWinning = false)
            }.onFailure {
                updateGamesAvailable(instantWinning = false)
            }
        }
    }
}

class GamesHubViewModelFactory(
    val useCase: AccountAdvantagesUseCase,
    val gamesUseCase: GamesUseCase,
    val tagManager: TagManager,
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return GamesHubViewModel(useCase, gamesUseCase, tagManager) as T
    }
}

data class UrlRedirectionData(val url: String, @StringRes val titleId: Int, val screenView: String?)
