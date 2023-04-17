package com.intermarche.moninter.data.network.games

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.games.GameSession
import com.intermarche.moninter.domain.games.GameSessionChance
import com.intermarche.moninter.domain.games.GameSessions

@Keep
data class GameSessionsJson(
    @SerializedName("sessions") val sessions: List<GameSessionJson>?
)

@Keep
data class GameSessionJson(
    @SerializedName("order_date") val date: String?,
    @SerializedName("session_id") val sessionId: Int?,
    @SerializedName("list_chance") val listChances: List<GameSessionChanceJson>?,
)

@Keep
data class GameSessionChanceJson(
    @SerializedName("chance_id") val chanceId: Int?,
    @SerializedName("nbr_try") val nbTries: Int?
)

fun GameSessionsJson.toDomain(): GameSessions? {
    return sessions?.mapNotNull { it.toDomain() }?.let {
        GameSessions(it)
    }
}

fun GameSessionJson.toDomain(): GameSession? {
    val chances = listChances?.mapNotNull { it.toDomain() }
    return if (sessionId != null && chances?.isNotEmpty() == true) {
        GameSession(
            date,
            sessionId,
            chances
        )
    } else null
}

fun GameSessionChanceJson.toDomain(): GameSessionChance? {
    return if (chanceId != null && nbTries != null) {
        GameSessionChance(chanceId, nbTries)
    } else null
}
