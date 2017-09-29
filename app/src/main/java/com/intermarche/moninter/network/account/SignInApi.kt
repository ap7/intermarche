package com.intermarche.moninter.network.account

import com.intermarche.moninter.data.auth.AuthResponse
import io.reactivex.Single
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface SignInApi {

    @FormUrlEncoded
    @POST("auth/realms/rcu/protocol/openid-connect/token")
    fun signIn(@Field("username") email: String,
               @Field("password") password: String,
               @Field("client_id") clientId: String,
               @Field("client_secret") clientSecret: String,
               @Field("grant_type") grantType: String): Single<AuthResponse>
}