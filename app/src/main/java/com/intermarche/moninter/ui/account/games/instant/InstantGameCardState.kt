package com.intermarche.moninter.ui.account.games.instant

import androidx.compose.ui.graphics.Color
import com.intermarche.moninter.domain.games.GameSession
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors

data class InstantGameCardState(
    val gameSessions: List<GameSession> = emptyList(),
    val firstSession: GameSession? = null,
    val secondCardDisplayed: Boolean = false,
    val thirdCardDisplayed: Boolean = false,
    val chancesNumber: Int = 0,
    val dateLimit: String = "",
    val loading: Boolean = false,
    val error: Boolean = false
)

data class InstantGameThemeUiState(
    val backgroundUrl: String? = null,
    val logoUrl: String? = null,
    val colorCode: Color = ItmColors.blueGrey,
    val prefix: String? = null,
    val description: String? = null,
    val suffix: String? = null,
    val dateFormatted: String = "",
    val endDate: String = "",
    val branded: Boolean = false,
    val loading: Boolean = false,
    val error: Boolean = false
)
