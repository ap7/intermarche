package com.intermarche.moninter.ui.account.games

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.annotation.Keep
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.INTERACTION_GAME_CHOICE
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.advantages.LoyaltyAdvantagesActivity
import com.intermarche.moninter.ui.account.games.instant.InstantGameActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.utils.getInstallTime
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.openWebView
import kotlinx.coroutines.launch
import javax.inject.Inject

class GamesHubActivity : BaseActivity(R.layout.generic_activity_nocart_compose) {

    companion object {
        const val KEY_GAMES_REDIRECTION = "games_redirection"
        fun createIntent(source: Context, redirectionType: GameHubEntry? = null): Intent {
            return if (FeatureFlippingConfig.isGameHubEnabled()) {
                source.intentFor<GamesHubActivity>().apply {
                    redirectionType?.let {
                        putExtra(KEY_GAMES_REDIRECTION, redirectionType)
                    }
                }
            } else {
                source.intentFor<AccountActivity>()
            }
        }
    }

    @Inject
    lateinit var viewModelFactory: GamesHubViewModelFactory
    private val viewModel by viewModels<GamesHubViewModel> { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                GamesHubScreen(viewModel.hubUiState.collectAsStateWithLifecycle().value, listener)
            }
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.urlRedirection.collect { redirectionData ->
                    redirectionData.screenView?.let { tag ->
                        tagManager.tagScreenView(tag)
                    }
                    openWebView(redirectionData.url, redirectionData.titleId)
                }
            }
        }
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.signedOutRedirection.collect {
                    goTo(AccountActivity.createIntent(this@GamesHubActivity))
                    finish()
                }
            }
        }
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.gameRedirection.collect {
                    listener.invoke(it)
                }
            }
        }
        viewModel.getLoyaltyStatus(intent.getSerializableExtra(KEY_GAMES_REDIRECTION) as? GameHubEntry)
    }

    private val listener: (GameHubEntry) -> Unit = {
        when (it) {
            GameHubEntry.INSTANT -> {
                goTo(InstantGameActivity.createIntent(this))
                tagManager.tagEvent(INTERACTION_GAME_CHOICE, "jeu_du_moment")
            }

            GameHubEntry.CHALLENGES -> {
                if (viewModel.loyaltyStatus == LoyaltyStatus.None) {
                    goTo(LoyaltyAdvantagesActivity.createIntent(this))
                } else {
                    viewModel.getWinningChallenges(getInstallTime().toString())
                }
                tagManager.tagEvent(INTERACTION_GAME_CHOICE, "defis_gagnants")
            }

            GameHubEntry.BIG_GAMES -> {
                openWebView(BuildConfig.GAMES_URL, R.string.games_big_games_title)
                tagManager.tagEvent(INTERACTION_GAME_CHOICE, "grands_jeux_fid")
            }

            GameHubEntry.INSTANT_WINNING -> {
                viewModel.getInstantWinAppUrl()
                tagManager.tagEvent(INTERACTION_GAME_CHOICE, "instant_gagnant")
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }

    override fun onBackPressed() {
        handleBack(AccountActivity.createIntent(this))
    }
}

@Keep
enum class GameHubEntry(
    val icon: Int,
    val title: Int,
    val subtitle: Int,
) {
    INSTANT(
        R.drawable.ic_games_instant,
        R.string.games_instant_title,
        R.string.games_instant_desc,
    ),
    CHALLENGES(
        R.drawable.ic_games_challenges,
        R.string.games_challenges_title,
        R.string.games_challenges_desc,
    ),
    BIG_GAMES(
        R.drawable.ic_games_big_games,
        R.string.games_big_games_title,
        R.string.games_big_games_desc,
    ),
    INSTANT_WINNING(
        R.drawable.ic_instant_winning,
        R.string.games_instant_win_title,
        R.string.games_instant_win_desc,
    ),
}

data class GameHubEntryUiState(val type: GameHubEntry, val loading: Boolean = false)

data class GamesHubUiState(val listGames: List<GameHubEntryUiState> = emptyList())
