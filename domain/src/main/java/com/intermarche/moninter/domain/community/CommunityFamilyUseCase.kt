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
    }

    suspend fun adhereToFamily(
        children: List<CommunityFamilyChild>,
        files: List<Pair<InputStream, String>>,
        type: CommunityStatusType
    ): Result<CommunityResponse> {
        return if (type == CommunityStatusType.REGISTRATION) {
            repo.sendFamilyAdhesion(
                getUserID(),
                CommunityRequest(
                    COMMUNITY_TYPE_FAMILY,
                    type.name,
                    children
                ),
                files
            )
        } else {
            repo.patchCommunityAdhesion(
                getUserID(),
                CommunityRequest(
                    COMMUNITY_TYPE_FAMILY,
                    type.name,
                    children
                ),
                files
            )
        }
    }

    suspend fun adhereToBaby(
        baby: CommunityBaby,
        type: CommunityStatusType
    ): Result<CommunityResponse> {
        return if (type == CommunityStatusType.REGISTRATION) {
            repo.sendBabyAdhesion(
                getUserID(),
                CommunityRequest(
                    COMMUNITY_TYPE_BABY,
                    type.name,
                    infant = baby
                )
            )
        } else {
            repo.patchBabyAdhesion(
                getUserID(),
                CommunityRequest(
                    COMMUNITY_TYPE_BABY,
                    type.name,
                    infant = baby
                )
            )
        }
    }

    suspend fun adhereToBudget(
        files: List<Pair<InputStream, String>>
    ): Result<CommunityResponse> {
        return repo.sendBudgetAdhesion(
            getUserID(),
            CommunityRequest(
                COMMUNITY_TYPE_BUDGET,
                CommunityStatusType.REGISTRATION.name,
            ),
            files
        )
    }

    private fun getUserID() = userProfile.getAuthProfile()?.accountId ?: ""

    suspend fun getFamilyAndBabyStatus(): Result<List<CommunityStatusResponse>> {
        return repo.getCommunitiesStatus(getUserID()).map {
            it.communities.filter { status ->
                status.communityType == CommunityType.BIG_FAMILY ||
                    status.communityType == CommunityType.BABY
            }
        }
    }

    suspend fun getBudgetStatus(): Result<CommunityStatusResponse?> {
        return repo.getCommunitiesStatus(getUserID()).map {
            it.communities.firstOrNull { status ->
                status.communityType == CommunityType.LIMITED_BUDGET
            }
        }
    }
}
