package com.intermarche.moninter.data.network.account.resetPassword

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class EmailRequestJson(@SerializedName("email") val email: String)

@Keep
data class NewPasswordRequestJson(
    @SerializedName("token") val token: String,
    @SerializedName("password") val password: String,
)
