package com.intermarche.moninter.data.network.versioning

import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path

interface AppVersioningApi {

    @GET("android-smartphone-{version}.json")
    @Headers("Cache-Control: no-cache")
    fun getInfos(@Path("version") version: String): VersionResponseJson
}
