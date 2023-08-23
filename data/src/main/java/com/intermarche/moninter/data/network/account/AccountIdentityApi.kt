package com.intermarche.moninter.data.network.account

import com.intermarche.moninter.data.network.account.entity.UpdateEmailRequest
import com.intermarche.moninter.data.network.account.entity.UpdatePasswordRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface AccountIdentityApi {

    @PUT("registration/v2/users/{userId}/email_update")
    suspend fun updateAccountEmail(
        @Path("userId") userId: String,
        @Body updateEmailRequest: UpdateEmailRequest,
    ): Response<Unit>

    @PUT("/auth/v2/identity/{userId}/password")
    suspend fun updateAccountPassword(
        @Path("userId") userId: String,
        @Body updatePasswordRequest: UpdatePasswordRequest,
    ): Response<Unit>

    @GET("/auth/v2/identity/{userId}/password/status")
    suspend fun verifyAccountPasswordUpdatable(@Path("userId") accountId: String): Response<Unit>
}
