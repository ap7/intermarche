package com.intermarche.moninter.ui.account.games.instant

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
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextSubtitle
import com.intermarche.moninter.ui.gamesDesignSystem.GamesCustomColor.gamesBackgroundShade
import com.intermarche.moninter.ui.gamesDesignSystem.GamesRewardSubtitle
import com.intermarche.moninter.ui.gamesDesignSystem.GamesRewardTitle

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
        verticalArrangement = Arrangement.spacedBy(16.dp),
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
                    .size(64.dp)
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
        Spacer(modifier = Modifier.height(8.dp))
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
                painterResource(id = R.drawable.ic_info),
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
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        uiState.prefix?.takeIf { it.isNotBlank() }?.let {
            GamesRewardSubtitle(it)
        }
        uiState.description?.takeIf { it.isNotBlank() }?.let {
            GamesRewardTitle(it)
        }
        uiState.suffix?.takeIf { it.isNotBlank() }?.let {
            GamesRewardSubtitle(it)
        }
    }
}

@Composable
fun InstantGameButtonPlay(
    listener: () -> Unit,
    modifier: Modifier = Modifier,
    uiState: InstantGameThemeUiState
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
            colorFilter = ColorFilter.tint(uiState.colorCode),
            modifier = modifier
        )
        Image(
            painterResource(id = R.drawable.img_games_button_play),
            contentScale = ContentScale.FillWidth,
            contentDescription = null,
            modifier = modifier
        )
    }
}

@Preview
@Composable
fun InstantGameRewardContainerFillPreview() {
    MonInterTheme {
        InstantGameContainer(InstantGameThemeUiState()) {
            InstantGameRewardContainer(InstantGameThemeUiState()) {}
        }
    }
}
