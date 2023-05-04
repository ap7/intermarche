package com.intermarche.moninter.domain.games

import androidx.annotation.Keep

@Keep
data class GameSessions(
    val sessions: List<GameSession>
)

@Keep
data class GameSession(
    val date: String?,
    val sessionId: Int,
    val listChances: List<GameSessionChance>,
)

@Keep
data class GameSessionChance(
    val chanceId: Int,
    val nbTries: Int
)

@Keep
data class GameSessionPlay(
    val winner: Boolean,
    val gameUrl: String,
)
