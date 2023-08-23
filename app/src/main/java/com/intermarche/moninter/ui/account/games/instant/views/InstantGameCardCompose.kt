package com.intermarche.moninter.ui.account.games.instant.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.games.GameSession
import com.intermarche.moninter.ui.account.games.instant.InstantGameAction
import com.intermarche.moninter.ui.account.games.instant.InstantGameCardState
import com.intermarche.moninter.ui.account.games.instant.InstantGameThemeUiState
import com.intermarche.moninter.ui.account.games.instant.InstantGameType
import com.intermarche.moninter.ui.account.games.instant.InstantGameUiState
import com.intermarche.moninter.ui.account.signup.loyalty.UiLoyaltyState
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.SubtitleB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.utils.quantityStringRes
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.ui.gamesDesignSystem.alfaSlabFont

@Composable
fun InstantGameCard(
    campaignState: InstantGameThemeUiState,
    uiState: InstantGameCardState,
    gameUiState: InstantGameUiState,
    listener: (InstantGameAction) -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (uiState.thirdCardDisplayed) {
            ItmCard(
                withElevation = true,
                containerColor = ItmColors.grey600,
                modifier = Modifier
                    .defaultMinSize(minHeight = 256.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
            ) { /* Empty Card for UI purpose */ }
        }
        if (uiState.secondCardDisplayed) {
            ItmCard(
                withElevation = true,
                containerColor = ItmColors.grey400,
                modifier = Modifier
                    .defaultMinSize(minHeight = 248.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
            ) { /* Empty Card for UI purpose */ }
        }
        Card(
            border = BorderStroke(5.dp, ItmColors.grey500),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 240.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
            ) {
                Text(
                    "${uiState.chancesNumber}",
                    fontFamily = alfaSlabFont,
                    fontSize = 44.sp,
                    textAlign = TextAlign.Center,
                )
                TextTitle2(
                    labelResData = quantityStringRes(
                        R.plurals.games_instant_card_title,
                        uiState.chancesNumber,
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                TextContentLR(
                    labelResData = stringRes(R.string.games_instant_card_desc, uiState.dateLimit),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                InstantGameButtonPlay(
                    campaignState,
                    loading = gameUiState.playLoading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    listener.invoke(InstantGameAction.PlaySession(uiState.firstSession?.sessionId.toString()))
                }
            }
        }
    }
}

@Composable
fun InstantGameCardEmpty(
    campaignState: InstantGameThemeUiState,
    listener: (InstantGameAction) -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        SubtitleB(
            labelRes = R.string.games_instant_card_empty_desc,
            color = ItmColors.white,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        InstantGameRegularButton(
            R.string.games_instant_card_empty_cta,
            campaignState,
            Modifier.fillMaxWidth(),
            border = !campaignState.branded,
        ) {
            listener.invoke(InstantGameAction.GoShopping)
        }
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun InstantGameCardSessions(
    campaignState: InstantGameThemeUiState,
    gameState: InstantGameUiState,
    cardSessionsState: InstantGameCardState,
    listener: (InstantGameAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        gameState.playError -> {
            InstantGameErrorNoCard()
        }

        cardSessionsState.loading -> {
            ItmLoaderLarge(Modifier.defaultMinSize(minHeight = 256.dp))
        }

        else -> {
            Column(modifier = modifier) {
                if (cardSessionsState.gameSessions.isEmpty()) {
                    InstantGameCardEmpty(campaignState, listener)
                } else {
                    InstantGameCard(
                        campaignState,
                        cardSessionsState,
                        gameState,
                        listener,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun InstantGameCardEmptyComposePreview() {
    MonInterTheme {
        InstantGameCompose(
            InstantGameThemeUiState(),
            InstantGameUiState(type = InstantGameType.CARD),
            UiLoyaltyState(),
            InstantGameCardState(),
            {},
            {},
        )
    }
}

private val session = GameSession("", 156, listOf())

@Preview
@Composable
private fun InstantGameCardThreeComposePreview() {
    MonInterTheme {
        InstantGameCompose(
            InstantGameThemeUiState(),
            InstantGameUiState(type = InstantGameType.CARD),
            UiLoyaltyState(),
            InstantGameCardState(
                listOf(session),
                session,
                true,
                true,
                2,
                "30 février",
            ),
            {},
            {},
        )
    }
}

@Preview
@Composable
private fun InstantGameCardTwoComposePreview() {
    MonInterTheme {
        InstantGameCompose(
            InstantGameThemeUiState(),
            InstantGameUiState(type = InstantGameType.CARD),
            UiLoyaltyState(),
            InstantGameCardState(
                listOf(session),
                session,
                true,
                false,
                1,
                "29 février",
            ),
            {},
            {},
        )
    }
}

@Preview
@Composable
private fun InstantGameCardOneComposePreview() {
    MonInterTheme {
        InstantGameCompose(
            InstantGameThemeUiState(),
            InstantGameUiState(type = InstantGameType.CARD),
            UiLoyaltyState(),
            InstantGameCardState(
                listOf(session),
                session,
                false,
                false,
                1,
                "28 février",
            ),
            {},
            {},
        )
    }
}
