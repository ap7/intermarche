package com.intermarche.moninter.domain.games

interface GamesRepository {

    suspend fun getSessions(
        userId: String,
        type: String,
        value: String,
    ): Result<GameSessions>

    suspend fun playSession(
        userId: String,
        sessionId: String,
        chanceId: String?
    ): Result<GameSessionPlay>

    suspend fun getCampaign(): Result<GameCampaign>
}
