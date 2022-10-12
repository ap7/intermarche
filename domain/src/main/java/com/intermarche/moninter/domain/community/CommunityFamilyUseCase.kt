package com.intermarche.moninter.domain.community

import com.intermarche.moninter.domain.UserProfile
import java.io.InputStream
import org.threeten.bp.LocalDate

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
        files: List<Pair<InputStream, String>>,
        type: CommunityStatusType
    ): Result<CommunityResponse> {
        return if (type == CommunityStatusType.REGISTRATION) {
            repo.sendBudgetAdhesion(
                getUserID(),
                CommunityRequest(
                    COMMUNITY_TYPE_BUDGET,
                    type.name,
                ),
                files
            )
        } else {
            repo.patchBudgetAdhesion(
                getUserID(),
                CommunityRequest(
                    COMMUNITY_TYPE_BUDGET,
                    type.name,
                ),
                files
            )
        }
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

    fun getApiStatusFromResponse(
        status: CommunityStatus?,
        expiration: LocalDate?
    ): CommunityStatusType {
        return when (status) {
            CommunityStatus.VALIDE -> CommunityStatusType.UPDATE
            CommunityStatus.REFUSE -> if (expiration != null) CommunityStatusType.EXTENSION
            else CommunityStatusType.UPDATE
            CommunityStatus.EN_COURS_DE_TRAITEMENT,
            CommunityStatus.ARRIVE_A_EXPIRATION,
            CommunityStatus.EXPIRE,
            CommunityStatus.CLOTURE,
            CommunityStatus.DESINSCRIT -> CommunityStatusType.EXTENSION
            CommunityStatus.INCONNU,
            null -> CommunityStatusType.REGISTRATION
        }
    }

    fun getApiTypeFromCommunityType(
        type: CommunityType,
        response: List<CommunityStatusResponse>
    ): CommunityStatusType {
        val matchingResponse = response.firstOrNull { it.communityType == type }
        return getApiStatusFromResponse(matchingResponse?.status, matchingResponse?.expirationDate)
    }
}
