package com.intermarche.moninter.data.network.community

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface CommunityApi {

    @Multipart
    @POST("/communities/v1/customers/{userId}/memberships")
    suspend fun sendFamilyAdhesion(
        @Path("userId") userId: String,
        @Part("request") request: CommunityFamilyRequestJson,
        @Part files: List<MultipartBody.Part>?,
    ): Response<CommunityFamilyResponseJson>

    @DELETE("/communities/v1/customers/{userId}/memberships")
    suspend fun deleteCommunityStatus(
        @Path("userId") userId: String,
        @Query("communityType") type: String,
    ): Response<CommunityFamilyResponseJson>

    @Multipart
    @PATCH("/communities/v1/customers/{userId}/memberships")
    suspend fun patchCommunityAdhesion(
        @Path("userId") userId: String,
        @Part("request") request: CommunityFamilyRequestJson,
        @Part files: List<MultipartBody.Part>?,
    ): Response<CommunityFamilyResponseJson>

    @GET("/communities/v1/customers/{userId}/memberships")
    suspend fun getCommunitiesStatus(
        @Path("userId") userId: String,
    ): Response<CommunitiesStatusResponseJson>
}
