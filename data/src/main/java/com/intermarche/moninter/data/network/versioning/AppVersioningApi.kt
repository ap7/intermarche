package com.intermarche.moninter.data.network.versioning

import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path

interface AppVersioningApi {

    @Headers("Cache-Control: no-cache")
    @GET("mobileversions/develop/android-smartphone-{version}.json")
    fun getInfos(@Path("version") version: String): Single<VersionResponseJson>

    //TODO je ne sais pas comment faire mieux en attendant d'avoir une URI identique en prod et en dev
    @Headers("Cache-Control: no-cache")
    @GET("mobileversions/android-smartphone-{version}.json")
    fun getInfosRelease(@Path("version") version: String): Single<VersionResponseJson>
}
