package com.intermarche.moninter.data.network.account.restPasword

import com.google.gson.annotations.SerializedName

data class EmailRequestJson(@SerializedName("email") val email: String)
data class NewPasswordRequestJson(
    @SerializedName("token") val token: String,
    @SerializedName("password") val password: String
)
