package com.intermarche.moninter.domain.community

import java.io.InputStream

interface CommunityRepository {

    suspend fun sendFamilyAdhesion(
        userId: String,
        body: CommunityRequest,
        files: List<Pair<InputStream, String>>,
    ): Result<CommunityResponse>

    suspend fun patchCommunityAdhesion(
        userId: String,
        body: CommunityRequest,
        files: List<Pair<InputStream, String>>,
    ): Result<CommunityResponse>

    suspend fun sendBabyAdhesion(
        userId: String,
        body: CommunityRequest,
    ): Result<CommunityResponse>

    suspend fun patchBabyAdhesion(
        userId: String,
        body: CommunityRequest,
    ): Result<CommunityResponse>

    suspend fun sendBudgetAdhesion(
        userId: String,
        body: CommunityRequest,
        files: List<Pair<InputStream, String>>,
    ): Result<CommunityResponse>

    suspend fun patchBudgetAdhesion(
        userId: String,
        body: CommunityRequest,
        files: List<Pair<InputStream, String>>,
    ): Result<CommunityResponse>

    suspend fun deleteCommunityAdhesion(
        userId: String,
        communityType: String,
    ): Result<CommunityResponse>

    suspend fun getCommunitiesStatus(userId: String): Result<CommunitiesStatusResponse>
}
