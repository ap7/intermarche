package com.intermarche.moninter.domain.community

import com.intermarche.moninter.domain.UserProfile
import java.io.InputStream

class CommunityFamilyUseCase(
    private val repo: CommunityRepository,
    private val userProfile: UserProfile
) {
    companion object {
        const val COMMUNITY_TYPE = "BIG_FAMILY"
        const val STATUS_TYPE = "REGISTRATION"
    }

    suspend fun adhereToFamily(
        children: List<CommunityFamilyChild>,
        files: List<Pair<InputStream, String>>
    ): Result<CommunityFamilyResponse> {
        return repo.sendFamilyAdhesion(
            userProfile.getAuthProfile()?.accountId ?: "",
            CommunityFamilyRequest(
                COMMUNITY_TYPE,
                STATUS_TYPE,
                children
            ),
            files
        )
    }
}
