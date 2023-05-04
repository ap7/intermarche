package com.intermarche.moninter.data.network.games

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.games.GameSessionPlay

@Keep
data class GameSessionPlayResponseJson(
    @SerializedName("winner") val winner: Boolean?,
    @SerializedName("gameUrl") val gameUrl: String?,
)

fun GameSessionPlayResponseJson.toDomain(): GameSessionPlay? {
    return if (winner != null && gameUrl != null) GameSessionPlay(winner, gameUrl) else null
}
