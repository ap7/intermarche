package com.intermarche.moninter.domain.games

import com.intermarche.moninter.domain.BusinessException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.checkout.UserNotConnectedException

const val GAME_REQUEST_RECEIPT_TYPE = "RECEIPT"

class GamesUseCase(
    private val repo: GamesRepository,
    private val userProfile: UserProfile,
) {

    suspend fun getSessionFromReceipt(receiptNumber: String): Result<GameSession> {
        val accountId = userProfile.getAuthProfile()?.accountId
        return if (accountId?.isEmpty() != false) {
            Result.failure(UserNotConnectedException())
        } else {
            repo.getSessions(accountId, GAME_REQUEST_RECEIPT_TYPE, receiptNumber).mapCatching {
                it.sessions.firstOrNull() ?: throw NoSessionFoundForReceipt()
            }
        }
    }

    suspend fun playFromReceipt(sessionId: String): Result<GameSessionPlay> {
        val accountId = userProfile.getAuthProfile()?.accountId
        return if (accountId?.isEmpty() != false) {
            Result.failure(UserNotConnectedException())
        } else {
            repo.playSession(accountId, sessionId)
        }
    }

    suspend fun getCampaign(): Result<GameCampaign> {
        return repo.getCampaign()
    }
}

class NoSessionFoundForReceipt : BusinessException()
