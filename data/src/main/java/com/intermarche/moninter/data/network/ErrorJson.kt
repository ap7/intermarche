package com.intermarche.moninter.data.network

import com.google.gson.annotations.SerializedName

data class ErrorJson(@SerializedName("code") val code: String?,
                     @SerializedName("message") val message: String?)
