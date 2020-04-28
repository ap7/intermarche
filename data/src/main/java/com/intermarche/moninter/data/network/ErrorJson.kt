package com.intermarche.moninter.data.network

import com.google.gson.annotations.SerializedName

data class ErrorJson(@SerializedName("code") val code: String?,
                     @SerializedName("message") val message: String?,
                     @SerializedName("errors") val errors: List<ErrorUnitJson>? = emptyList())

data class ErrorUnitJson(@SerializedName("code") val code: String?,
                         @SerializedName("message") val message: String?)