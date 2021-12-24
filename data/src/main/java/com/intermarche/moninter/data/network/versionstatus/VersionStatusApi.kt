package com.intermarche.moninter.data.network.versionstatus

import io.reactivex.Single
import retrofit2.http.GET

interface VersionStatusApi {
    @GET("mobileversions/status.json")
    fun getAppVersionStatus(): Single<VersionStatusJson>
}
