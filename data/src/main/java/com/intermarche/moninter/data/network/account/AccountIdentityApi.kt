package com.intermarche.moninter.data.network.account

import com.intermarche.moninter.data.network.account.entity.UpdateEmailRequest
import com.intermarche.moninter.data.network.account.entity.UpdatePasswordRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.PUT
import retrofit2.http.Path

interface AccountIdentityApi {

    // This is not used for now, will be used on next future.
    @PUT("/auth/v2/identity/{userId}/email")
    suspend fun updateAccountEmail(
        @Path("userId") userId: String,
        @Body updateEmailRequest: UpdateEmailRequest
    ): Response<Unit>

    @PUT("/auth/v2/identity/{userId}/password")
    suspend fun updateAccountPassword(
        @Path("userId") userId: String,
        @Body updatePasswordRequest: UpdatePasswordRequest
    ): Response<Unit>
}
