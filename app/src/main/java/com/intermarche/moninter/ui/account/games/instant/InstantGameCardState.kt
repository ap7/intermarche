package com.intermarche.moninter.ui.account.games.instant

import androidx.compose.ui.graphics.Color
import com.intermarche.moninter.domain.games.GameSession

data class InstantGameCardState(
    val gameSessions: List<GameSession> = emptyList(),
    val firstSession: GameSession? = null,
    val secondCardDisplayed: Boolean = false,
    val thirdCardDisplayed: Boolean = false,
    val chancesNumber: Int = 0,
    val dateLimit: String = ""
)

data class InstantGameThemeUiState(
    val backgroundUrl: String? = null,
    val logoUrl: String? = null,
    val colorCode: Color = Color.DarkGray,
    val prefix: String? = null,
    val description: String? = null,
    val suffix: String? = null,
    val dateFormatted: String = "",
    val endDate: String = "",
    val branded: Boolean = false
)
