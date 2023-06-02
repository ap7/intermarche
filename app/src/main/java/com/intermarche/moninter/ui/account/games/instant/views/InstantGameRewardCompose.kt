package com.intermarche.moninter.ui.account.games.instant.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.games.instant.InstantGameAction
import com.intermarche.moninter.ui.account.games.instant.InstantGameCardState
import com.intermarche.moninter.ui.account.games.instant.InstantGameThemeUiState
import com.intermarche.moninter.ui.account.games.instant.InstantGameUiState
import com.intermarche.moninter.ui.account.signup.loyalty.LoyaltySingleEvent
import com.intermarche.moninter.ui.account.signup.loyalty.UiLoyaltyState
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont

@Composable
fun InstantGameRewardResultContainer(
    campaignState: InstantGameThemeUiState,
    uiState: InstantGameUiState,
    instantGameCardState: InstantGameCardState,
    cardUiState: UiLoyaltyState,
    listener: (InstantGameAction) -> Unit,
    event: (LoyaltySingleEvent) -> Unit,
    content: @Composable () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            verticalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            if (!uiState.hideRewardCard) content()
            if (uiState.hasCard) {
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    if (instantGameCardState.gameSessions.isEmpty()) {
                        InstantGameCardEmpty(campaignState, listener)
                    } else {
                        InstantGameCard(campaignState, instantGameCardState, listener)
                    }
                }
            } else {
                InstantGameCardCreation(campaignState, uiState, cardUiState, event, listener)
            }
        }
    }
}

@Composable
fun InstantGameRewardBase(
    title: Int,
    subtitle: Int,
    anim: Int,
    sizeAnim: Dp,
    topSpace: Dp = 0.dp
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Spacer(modifier = Modifier.height(80.dp))
            ItmCard(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth(),
                withElevation = true
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                ) {
                    Spacer(modifier = Modifier.height(40.dp))
                    Text(
                        stringResource(id = title).uppercase(),
                        fontFamily = intermarcheFont,
                        fontSize = 32.sp,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.ExtraBold
                    )
                    TextContentLR(labelRes = subtitle, textAlign = TextAlign.Center)
                }
            }
        }
        Column(modifier = Modifier.align(Alignment.TopCenter)) {
            Spacer(modifier = Modifier.height(topSpace))
            val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(anim))
            LottieAnimation(
                composition,
                iterations = LottieConstants.IterateForever,
                modifier = Modifier.height(sizeAnim)
            )
        }
    }
}

@Composable
fun InstantGameRewardWin() {
    InstantGameRewardBase(
        R.string.games_instant_reward_win_title,
        R.string.games_instant_reward_win_desc,
        R.raw.anim_games_win,
        200.dp
    )
}

@Composable
fun InstantGameRewardLose() {
    InstantGameRewardBase(
        R.string.games_instant_reward_lose_title,
        R.string.games_instant_reward_lose_desc,
        R.raw.anim_games_lose,
        112.dp,
        32.dp
    )
}

@Preview
@Composable
private fun InstantGameRewardPreview() {
    MonInterTheme {
        InstantGameRewardWin()
    }
}

@Preview
@Composable
private fun InstantGameRewardLosePreview() {
    MonInterTheme {
        InstantGameRewardLose()
    }
}

@Preview
@Composable
private fun InstantGameRewardContainerPreview() {
    MonInterTheme {
        InstantGameRewardResultContainer(
            InstantGameThemeUiState(),
            InstantGameUiState(),
            InstantGameCardState(),
            UiLoyaltyState(),
            {},
            {},
            {
                InstantGameRewardWin()
            },
        )
    }
}
