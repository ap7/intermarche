package com.intermarche.moninter.ui.account.games.instant.views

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
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.ImageLoadingOptions
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.account.games.instant.InstantGameThemeUiState
import com.intermarche.moninter.ui.designsystem.atoms.buttonShape
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextSubtitle
import com.intermarche.moninter.ui.gamesDesignSystem.GameTextSubtitle
import com.intermarche.moninter.ui.gamesDesignSystem.GameTextTitle
import com.intermarche.moninter.ui.gamesDesignSystem.gamesBackgroundShade

@Composable
fun InstantGameContainer(
    uiState: InstantGameThemeUiState,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .background(uiState.colorCode)
            .fillMaxSize()
    ) {
        uiState.backgroundUrl?.let {
            LoadImage(
                imageUrl = it,
                imageOptions = ImageLoadingOptions(contentScale = ContentScale.Crop),
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(gamesBackgroundShade)
            )
        } ?: kotlin.run {
            Image(
                painterResource(id = R.drawable.img_bg_games),
                null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )
        }
        content()
    }
}

@Composable
fun InstantGameRewardContainer(
    uiState: InstantGameThemeUiState,
    content: @Composable () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        InstantGameRewardText(uiState)
        uiState.logoUrl?.let {
            LoadImage(
                imageUrl = it,
                modifier = Modifier
                    .size(80.dp)
                    .align(Alignment.CenterHorizontally)
            )
        } ?: kotlin.run {
            Image(
                painterResource(id = R.drawable.img_games_stars),
                null,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
        TextSubtitle(
            uiState.dateFormatted,
            textAlign = TextAlign.Center,
            color = ItmColors.white,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(4.dp))
        content()
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally)
                .padding(vertical = 8.dp)
        ) {
            Icon(
                painterResource(id = R.drawable.ic_community_infos),
                contentDescription = null,
                tint = ItmColors.white,
                modifier = Modifier
                    .size(32.dp)
                    .padding(end = 16.dp)
            )
            TextSubtitle(
                labelRes = R.string.games_instant_how_to_play,
                textAlign = TextAlign.Center,
                color = ItmColors.white,
            )
        }
    }
}

@Composable
fun InstantGameRewardText(uiState: InstantGameThemeUiState) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        uiState.prefix?.takeIf { it.isNotBlank() }?.let { GameTextSubtitle(it) }
        uiState.description?.takeIf { it.isNotBlank() }?.let { GameTextTitle(it) }
        uiState.suffix?.takeIf { it.isNotBlank() }?.let { GameTextSubtitle(it) }
    }
}

@Composable
fun InstantGameButtonPlay(
    uiState: InstantGameThemeUiState,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    listener: () -> Unit,
) {
    Box(
        modifier = Modifier.clickable {
            listener.invoke()
        }
    ) {
        Image(
            painterResource(id = R.drawable.img_games_button_play_bg),
            contentScale = ContentScale.FillWidth,
            contentDescription = null,
            colorFilter = ColorFilter.tint(if (enabled) uiState.colorCode else ItmColors.grey300),
            modifier = modifier
        )
        Image(
            painterResource(
                id = if (enabled) R.drawable.img_games_button_play
                else R.drawable.img_games_button_play_disabled
            ),
            contentScale = ContentScale.FillWidth,
            contentDescription = null,
            modifier = modifier
        )
    }
}

@Composable
fun InstantGameRegularButton(
    wordingRes: Int,
    uiState: InstantGameThemeUiState,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    listener: () -> Unit,
) {
    Button(
        { listener.invoke() },
        enabled = enabled,
        shape = buttonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = uiState.colorCode,
            disabledContainerColor = ItmColors.outline,
            disabledContentColor = ItmColors.grey700
        ),
        modifier = modifier
    ) {
        TextContentMB(
            labelRes = wordingRes,
            color = ItmColors.white,
            modifier = Modifier
        )
    }
}

@Preview
@Composable
private fun InstantGameRewardContainerFillPreview() {
    MonInterTheme {
        InstantGameContainer(InstantGameThemeUiState()) {
            InstantGameRewardContainer(InstantGameThemeUiState()) {}
        }
    }
}
