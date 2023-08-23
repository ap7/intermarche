package com.intermarche.moninter.data.network.games

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.games.GameSession
import com.intermarche.moninter.domain.games.GameSessionChance
import com.intermarche.moninter.domain.games.GameSessions

@Keep
data class GameSessionsJson(
    @SerializedName("sessions") val sessions: List<GameSessionJson>?,
)

@Keep
data class GameSessionJson(
    @SerializedName("orderDate") val date: String?,
    @SerializedName("id") val sessionId: Int?,
    @SerializedName("attempts") val listChances: List<GameSessionChanceJson>?,
)

@Keep
data class GameSessionChanceJson(
    @SerializedName("id") val chanceId: Int?,
    @SerializedName("numberTry") val nbTries: Int?,
)

fun GameSessionsJson.toDomain(): GameSessions {
    return sessions?.mapNotNull { it.toDomain() }?.let {
        GameSessions(it)
    } ?: GameSessions(emptyList())
}

fun GameSessionJson.toDomain(): GameSession? {
    val chances = listChances?.mapNotNull { it.toDomain() }
    return if (sessionId != null && chances?.isNotEmpty() == true) {
        GameSession(
            date,
            sessionId,
            chances,
        )
    } else {
        null
    }
}

fun GameSessionChanceJson.toDomain(): GameSessionChance? {
    return if (chanceId != null) {
        GameSessionChance(chanceId)
    } else {
        null
    }
}
