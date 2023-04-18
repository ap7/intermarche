package com.intermarche.moninter.data.network.games

import androidx.annotation.Keep
import com.intermarche.moninter.data.network.executeSafeApiResponse
import com.intermarche.moninter.domain.games.GameCampaign
import com.intermarche.moninter.domain.games.GameSessionPlay
import com.intermarche.moninter.domain.games.GameSessions
import com.intermarche.moninter.domain.games.GamesRepository
import com.intermarche.moninter.tools.log.ExceptionReporter
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GamesRepositoryImpl(
    val api: GamesApi,
    val exceptionReporter: ExceptionReporter,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) :
    GamesRepository {

    override suspend fun getSessions(
        userId: String,
        type: String,
        value: String,
    ): Result<GameSessions> {
        return executeSafeApiResponse {
            api.getSessions(userId, GamesSessionRequestJson(type, value))
        }.mapCatching { sessionJson ->
            sessionJson.toDomain() ?: kotlin.run {
                val exception = GameMalFormedDataException(
                    "Game data consistency error: $sessionJson"
                )
                exceptionReporter.reportException(exception)
                throw exception
            }
        }
    }

    override suspend fun playSession(
        userId: String,
        sessionId: String,
        chanceId: String?
    ): Result<GameSessionPlay> {
        return executeSafeApiResponse {
            api.playSession(userId, GamesSessionPlayRequestJson(sessionId, chanceId))
        }.mapCatching { burnSession ->
            burnSession.toDomain() ?: kotlin.run {
                val exception = PlaySessionMalFormedDataException(
                    "Burn session data consistency error: $burnSession"
                )
                exceptionReporter.reportException(exception)
                throw exception
            }
        }
    }

    override suspend fun getCampaign(): Result<GameCampaign> {
        return withContext(backgroundDispatcher) {
            executeSafeApiResponse {
                api.getCampaign()
            }.mapCatching { campaign ->
                campaign.toDomain() ?: kotlin.run {
                    val exception = NoCampaignThemeException(
                        "No campaign found: $campaign"
                    )
                    exceptionReporter.reportException(exception)
                    throw exception
                }
            }
        }
    }
}

@Keep
class GameMalFormedDataException(session: String) : IllegalStateException(session)

@Keep
class PlaySessionMalFormedDataException(session: String) : IllegalStateException(session)

@Keep
class NoCampaignThemeException(session: String) : IllegalStateException(session)
