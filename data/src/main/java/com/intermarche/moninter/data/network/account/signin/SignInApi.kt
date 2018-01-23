package com.intermarche.moninter.data.network.account.signin

import io.reactivex.Single
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface SignInApi {

    @FormUrlEncoded
    @POST("auth/realms/red-mobile/protocol/openid-connect/token")
    fun signIn(@Field("username") email: String,
               @Field("password") password: String,
               @Field("client_id") clientId: String,
               @Field("grant_type") grantType: String): Single<AuthResponseJson>
}