package com.intermarche.moninter.data.network.versioning

import io.reactivex.Single
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface AppVersioningApi {

    @GET("mobileversions/develop/android-{version}.json")
    fun getInfos(@Path("version") version: String): Single<Response<VersionResponseJson>>
}
