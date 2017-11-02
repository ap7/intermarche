package com.intermarche.moninter.data.network

import com.google.gson.annotations.SerializedName

data class HttpError(@SerializedName("reponse") val response: Response) {
    data class Response(val errorMessage: String)
}
