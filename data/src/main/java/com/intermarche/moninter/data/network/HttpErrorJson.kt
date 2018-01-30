package com.intermarche.moninter.data.network

import com.google.gson.annotations.SerializedName

internal data class HttpErrorJson(@SerializedName("reponse") val response: ResponseJson) {
    data class ResponseJson(val errorMessage: String)
}
