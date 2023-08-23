package com.intermarche.moninter.ui.account.games.instant.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.ImageLoadingOptions
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.account.games.instant.InstantGameAction
import com.intermarche.moninter.ui.account.games.instant.InstantGameThemeUiState
import com.intermarche.moninter.ui.account.games.instant.InstantGameType
import com.intermarche.moninter.ui.account.games.instant.InstantGameUiState
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.atoms.buttonShape
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextSubtitle
import com.intermarche.moninter.ui.gamesDesignSystem.GameTextSubtitle
import com.intermarche.moninter.ui.gamesDesignSystem.GameTextTitle
import com.intermarche.moninter.ui.gamesDesignSystem.gamesBackgroundShade
import com.intermarche.moninter.ui.gamesDesignSystem.gamesError

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstantGameContainer(
    uiState: InstantGameThemeUiState,
    gameUiState: InstantGameUiState,
    listener: (InstantGameAction) -> Unit,
    content: @Composable () -> Unit,
) {
    val color = if (uiState.error) gamesError else uiState.colorCode
    Box(
        modifier = Modifier
            .background(color)
            .fillMaxSize(),
    ) {
        uiState.backgroundUrl?.let {
            LoadImage(
                imageUrl = it,
                imageOptions = ImageLoadingOptions(contentScale = ContentScale.Crop),
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(gamesBackgroundShade),
            )
        } ?: kotlin.run {
            Image(
                painterResource(id = R.drawable.img_bg_games),
                null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
            )
        }
        when {
            uiState.loading -> {
                ItmLoaderLarge()
            }

            uiState.error -> {
                InstantGameErrorCard(
                    Modifier
                        .align(Alignment.Center)
                        .padding(16.dp),
                )
            }

            else -> {
                Scaffold(
                    containerColor = Color.Transparent,
                    contentColor = Color.Transparent,
                    bottomBar = {
                        when (gameUiState.type) {
                            InstantGameType.CARD,
                            InstantGameType.INPUT,
                            -> InstantGameRules(listener)

                            InstantGameType.REWARD ->
                                if (gameUiState.hasCard) {
                                    InstantGameHowToPlay(listener)
                                } else {
                                    InstantGamePlayAgain(listener)
                                }

                            InstantGameType.CARD_CREATED -> {}
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(it),
                    ) {
                        content()
                    }
                }
            }
        }
    }
}

@Composable
fun InstantGameRewardContainer(
    uiState: InstantGameThemeUiState,
    listener: (InstantGameAction) -> Unit = {},
    content: @Composable () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        InstantGameRewardText(uiState)
        uiState.logoUrl?.let {
            LoadImage(
                imageUrl = it,
                modifier = Modifier
                    .size(80.dp)
                    .align(Alignment.CenterHorizontally),
            )
        } ?: kotlin.run {
            Image(
                painterResource(id = R.drawable.img_games_stars),
                null,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
        TextSubtitle(
            uiState.dateFormatted,
            textAlign = TextAlign.Center,
            color = ItmColors.white,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(4.dp))
        InstantGameHowToPlay(listener)
        content()
    }
}

@Composable
fun InstantGameHowToPlay(listener: (InstantGameAction) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { listener.invoke(InstantGameAction.HowToPlay) },
    ) {
        Icon(
            painterResource(id = R.drawable.ic_community_infos),
            contentDescription = null,
            tint = ItmColors.white,
            modifier = Modifier
                .size(32.dp)
                .padding(end = 16.dp),
        )
        TextSubtitle(
            labelRes = R.string.games_instant_how_to_play,
            textAlign = TextAlign.Center,
            color = ItmColors.white,
        )
    }
}

@Composable
fun InstantGameRules(listener: (InstantGameAction) -> Unit, modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { listener.invoke(InstantGameAction.Rules) },
    ) {
        TextContentSR(
            labelRes = R.string.games_instant_how_to_play_rules,
            textAlign = TextAlign.Center,
            color = ItmColors.white,
        )
    }
}

@Composable
fun InstantGamePlayAgain(listener: (InstantGameAction) -> Unit) {
    TextSubtitle(
        labelRes = R.string.games_instant_reward_no_card_play_again,
        textAlign = TextAlign.Center,
        color = ItmColors.white,
        modifier = Modifier
            .padding(bottom = 16.dp)
            .fillMaxWidth()
            .clickable {
                listener.invoke(InstantGameAction.ResetStep)
            },
    )
}

@Composable
fun InstantGameRewardText(uiState: InstantGameThemeUiState) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        uiState.prefix?.takeIf { it.isNotBlank() }?.let { GameTextSubtitle(it) }
        uiState.description?.takeIf { it.isNotBlank() }?.let { GameTextTitle(it) }
        uiState.suffix?.takeIf { it.isNotBlank() }?.let { GameTextSubtitle(it) }
    }
}

@Composable
fun InstantGameErrorCard(modifier: Modifier = Modifier) {
    ItmCard(
        modifier = modifier.padding(8.dp),
        withElevation = true,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 40.dp),
        ) {
            Icon(
                painterResource(id = R.drawable.ic_warning_games),
                contentDescription = null,
                tint = ItmColors.grey700,
                modifier = Modifier.size(48.dp),
            )
            TextContentMB(
                labelRes = R.string.games_instant_error_title,
                textAlign = TextAlign.Center,
            )
            TextContentMR(
                labelRes = R.string.games_instant_error_desc,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun InstantGameErrorNoCard(modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 48.dp),
    ) {
        Icon(
            painterResource(id = R.drawable.ic_warning_games),
            contentDescription = null,
            tint = ItmColors.white,
            modifier = Modifier.size(48.dp),
        )
        TextContentLB(
            labelRes = R.string.games_instant_error_title,
            textAlign = TextAlign.Center,
            color = ItmColors.white,
        )
        TextContentMSB(
            labelRes = R.string.games_instant_error_desc,
            textAlign = TextAlign.Center,
            color = ItmColors.white,
        )
    }
}

@Composable
fun InstantGameButtonPlay(
    uiState: InstantGameThemeUiState,
    enabled: Boolean = true,
    loading: Boolean = false,
    modifier: Modifier = Modifier,
    listener: () -> Unit,
) {
    if (loading) {
        ItmLoaderLarge(Modifier.size(40.dp), false)
    } else {
        Box(
            modifier = Modifier.clickable {
                if (enabled) listener.invoke()
            },
        ) {
            Image(
                painterResource(id = R.drawable.img_games_button_play_bg),
                contentScale = ContentScale.FillWidth,
                contentDescription = null,
                colorFilter = ColorFilter.tint(if (enabled) uiState.colorCode else ItmColors.grey300),
                modifier = modifier,
            )
            Image(
                painterResource(
                    id = if (enabled) {
                        R.drawable.img_games_button_play
                    } else {
                        R.drawable.img_games_button_play_disabled
                    },
                ),
                contentScale = ContentScale.FillWidth,
                contentDescription = null,
                modifier = modifier,
            )
        }
    }
}

@Composable
fun InstantGameRegularButton(
    wordingRes: Int,
    uiState: InstantGameThemeUiState,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    border: Boolean = false,
    listener: () -> Unit,
) {
    Button(
        { listener.invoke() },
        enabled = enabled,
        border = if (border) BorderStroke(2.dp, ItmColors.white) else null,
        shape = buttonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = uiState.colorCode,
            disabledContainerColor = ItmColors.outline,
            disabledContentColor = ItmColors.grey700,
        ),
        modifier = modifier,
    ) {
        TextContentLB(
            labelRes = wordingRes,
            color = ItmColors.white,
            modifier = Modifier,
        )
    }
}

@Preview
@Composable
private fun InstantGameRewardContainerFillPreview() {
    MonInterTheme {
        InstantGameContainer(InstantGameThemeUiState(), InstantGameUiState(), {}) {
            InstantGameRewardContainer(InstantGameThemeUiState()) {}
        }
    }
}
