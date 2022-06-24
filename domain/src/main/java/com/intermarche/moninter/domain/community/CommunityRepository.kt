package com.intermarche.moninter.domain.community

import java.io.InputStream

interface CommunityRepository {

    suspend fun sendFamilyAdhesion(
        userId: String,
        body: CommunityFamilyRequest,
        files: List<Pair<InputStream, String>>,
    ): Result<CommunityFamilyResponse>
}
