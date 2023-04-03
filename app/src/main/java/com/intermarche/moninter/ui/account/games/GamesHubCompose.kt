package com.intermarche.moninter.ui.account.games

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle1

@Composable
fun GamesHubScreen(uiState: GamesHubUiState, listener: (GameHubEntry) -> Unit) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .background(ItmColors.blueGrey)
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        items(uiState.listGames) {
            GamesHubCard(it, listener)
        }
    }
}

@Composable
fun GamesHubCard(data: GameHubEntryUiState, listener: (GameHubEntry) -> Unit) {
    ItmCard(
        modifier = Modifier.fillMaxWidth(),
        withElevation = true,
        onClick = { listener.invoke(data.type) }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
            ) {
                Image(
                    painterResource(data.type.icon), null, modifier = Modifier.size(48.dp)
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TextTitle1(labelRes = data.type.title)
                    TextContentSR(labelRes = data.type.subtitle)
                }
            }
            ItmFilledButton(
                labelRes = R.string.games_play,
                onClick = { listener.invoke(data.type) },
                isLoading = data.loading,
                enabled = !data.loading,
                modifier = Modifier.align(
                    Alignment.End
                )
            )
        }
    }
}

@Preview
@Composable
fun GamesHubScreenNoGamePreview() {
    MonInterTheme {
        GamesHubScreen(
            GamesHubUiState(
                listOf(
                    GameHubEntryUiState(GameHubEntry.CHALLENGES),
                    GameHubEntryUiState(GameHubEntry.BIG_GAMES)
                )
            )
        ) {
        }
    }
}

@Preview
@Composable
fun GamesHubScreenGamePreview() {
    MonInterTheme {
        GamesHubScreen(
            GamesHubUiState(
                listOf(
                    GameHubEntryUiState(GameHubEntry.INSTANT),
                    GameHubEntryUiState(GameHubEntry.CHALLENGES, true),
                    GameHubEntryUiState(GameHubEntry.BIG_GAMES)
                )
            )
        ) {
        }
    }
}
