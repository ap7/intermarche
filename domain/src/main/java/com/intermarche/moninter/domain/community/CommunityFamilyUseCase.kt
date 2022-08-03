package com.intermarche.moninter.domain.community

import com.intermarche.moninter.domain.UserProfile
import java.io.InputStream

class CommunityFamilyUseCase(
    private val repo: CommunityRepository,
    private val userProfile: UserProfile
) {
    companion object {
        const val COMMUNITY_TYPE_FAMILY = "BIG_FAMILY"
        const val COMMUNITY_TYPE_BABY = "BABY"
        const val COMMUNITY_TYPE_BUDGET = "LIMITED_BUDGET"
        const val STATUS_TYPE = "REGISTRATION"
    }

    suspend fun adhereToFamily(
        children: List<CommunityFamilyChild>,
        files: List<Pair<InputStream, String>>
    ): Result<CommunityResponse> {
        return repo.sendFamilyAdhesion(
            userProfile.getAuthProfile()?.accountId ?: "",
            CommunityRequest(
                COMMUNITY_TYPE_FAMILY,
                STATUS_TYPE,
                children
            ),
            files
        )
    }

    suspend fun adhereToBaby(
        baby: CommunityBaby
    ): Result<CommunityResponse> {
        return repo.sendBabyAdhesion(
            userProfile.getAuthProfile()?.accountId ?: "",
            CommunityRequest(
                COMMUNITY_TYPE_BABY,
                STATUS_TYPE,
                infant = baby
            )
        )
    }

    suspend fun adhereToBudget(
        files: List<Pair<InputStream, String>>
    ): Result<CommunityResponse> {
        return repo.sendBudgetAdhesion(
            userProfile.getAuthProfile()?.accountId ?: "",
            CommunityRequest(
                COMMUNITY_TYPE_BUDGET,
                STATUS_TYPE,
            ),
            files
        )
    }
}
