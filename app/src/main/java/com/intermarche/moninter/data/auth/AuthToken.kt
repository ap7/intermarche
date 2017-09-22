package com.intermarche.moninter.data.auth

import com.google.gson.annotations.SerializedName

data class AuthToken(@SerializedName("access_token") val accessToken: String,
                     @SerializedName("expires_in") val expiresIn: Int,
                     @SerializedName("refresh_expires_in") val refreshExpiresIn: Int,
                     @SerializedName("refresh_token") val refreshToken: String)