package com.intermarche.moninter.data.network.community

import com.intermarche.moninter.data.network.executeSafeApiResponse
import com.intermarche.moninter.domain.community.CommunitiesStatusResponse
import com.intermarche.moninter.domain.community.CommunityRepository
import com.intermarche.moninter.domain.community.CommunityRequest
import com.intermarche.moninter.domain.community.CommunityResponse
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.InputStream

class CommunityFamilyRepositoryImpl(private val api: CommunityApi) : CommunityRepository {

    override suspend fun sendFamilyAdhesion(
        userId: String,
        body: CommunityRequest,
        files: List<Pair<InputStream, String>>,
    ): Result<CommunityResponse> {
        return executeSafeApiResponse {
            api.sendFamilyAdhesion(
                userId,
                body.toData(),
                convertInputStreamToPart(files),
            )
        }.mapCatching {
            it.toDomain()
        }
    }

    override suspend fun patchCommunityAdhesion(
        userId: String,
        body: CommunityRequest,
        files: List<Pair<InputStream, String>>,
    ): Result<CommunityResponse> {
        return executeSafeApiResponse {
            api.patchCommunityAdhesion(
                userId,
                body.toData(),
                convertInputStreamToPart(files),
            )
        }.mapCatching {
            it.toDomain()
        }
    }

    override suspend fun sendBudgetAdhesion(
        userId: String,
        body: CommunityRequest,
        files: List<Pair<InputStream, String>>,
    ): Result<CommunityResponse> {
        return executeSafeApiResponse {
            api.sendFamilyAdhesion(
                userId,
                body.toData(),
                convertInputStreamToPart(files),
            )
        }.mapCatching {
            it.toDomain()
        }
    }

    override suspend fun patchBudgetAdhesion(
        userId: String,
        body: CommunityRequest,
        files: List<Pair<InputStream, String>>,
    ): Result<CommunityResponse> {
        return executeSafeApiResponse {
            api.patchCommunityAdhesion(
                userId,
                body.toData(),
                convertInputStreamToPart(files),
            )
        }.mapCatching {
            it.toDomain()
        }
    }

    override suspend fun deleteCommunityAdhesion(
        userId: String,
        communityType: String,
    ): Result<CommunityResponse> {
        return executeSafeApiResponse {
            api.deleteCommunityStatus(
                userId,
                communityType,
            )
        }.mapCatching {
            it.toDomain()
        }
    }

    override suspend fun getCommunitiesStatus(userId: String): Result<CommunitiesStatusResponse> {
        return executeSafeApiResponse {
            api.getCommunitiesStatus(userId)
        }.mapCatching { it.toDomain().getOrNull()!! }
    }

    override suspend fun sendBabyAdhesion(
        userId: String,
        body: CommunityRequest,
    ): Result<CommunityResponse> {
        return executeSafeApiResponse {
            api.sendFamilyAdhesion(
                userId,
                body.toData(),
                null,
            )
        }.mapCatching {
            it.toDomain()
        }
    }

    override suspend fun patchBabyAdhesion(
        userId: String,
        body: CommunityRequest,
    ): Result<CommunityResponse> {
        return executeSafeApiResponse {
            api.patchCommunityAdhesion(
                userId,
                body.toData(),
                null,
            )
        }.mapCatching {
            it.toDomain()
        }
    }

    private fun convertInputStreamToPart(
        listFiles: List<Pair<InputStream, String>>,
    ): List<MultipartBody.Part> {
        return listFiles.map {
            val requestFile =
                it.first.readBytes().toRequestBody("multipart/form-data".toMediaTypeOrNull())
            MultipartBody.Part.createFormData("files", it.second, requestFile)
        }
    }
}
