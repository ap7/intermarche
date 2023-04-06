package com.intermarche.moninter.ui.account.games

import android.content.Context
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.games.instant.InstantGameActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject
import kotlinx.coroutines.launch
import proguard.annotation.Keep

class GamesHubActivity : NavigableActivity(R.layout.generic_activity_nocart_compose, Type.ACCOUNT) {

    companion object {
        const val KEY_GAMES_REDIRECTION = "games_redirection"
        fun createIntent(source: Context, redirectionType: GameHubEntry? = null) =
            source.intentFor<GamesHubActivity>().apply {
                redirectionType?.let {
                    putExtra(KEY_GAMES_REDIRECTION, redirectionType)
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
                GamesHubScreen(viewModel.hubUiState.collectAsState().value, listener)
            }
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.urlRedirection.collect { openCustomTab(it) }
            }
        }

        (intent.getSerializableExtra(KEY_GAMES_REDIRECTION) as? GameHubEntry)?.let {
            listener.invoke(it)
        }
    }

    private val listener: (GameHubEntry) -> Unit = {
        when (it) {
            GameHubEntry.INSTANT -> {
                goTo(InstantGameActivity.createIntent(this))
            }
            GameHubEntry.CHALLENGES -> {
                viewModel.getWinningChallenges()
            }
            GameHubEntry.BIG_GAMES -> {
                openCustomTab(BuildConfig.GAMES_URL)
            }
        }
    }
}

@Keep
enum class GameHubEntry(
    val icon: Int,
    val title: Int,
    val subtitle: Int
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
    )
}

data class GameHubEntryUiState(val type: GameHubEntry, val loading: Boolean = false)

data class GamesHubUiState(val listGames: List<GameHubEntryUiState> = emptyList())
