package com.intermarche.moninter.data.network.versioning

import com.intermarche.moninter.data.BuildConfig
import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.domain.versioning.AppVersioningRepository
import io.reactivex.Single


class NetworkAppVersioningRepository(private val appVersioningApi: AppVersioningApi) : AppVersioningRepository {
    override fun getVersionInfos(version: String): Single<AppVersionInfos> {
        return if (BuildConfig.BUILD_TYPE != "release") {
            appVersioningApi.getInfos(version)
                    .map { response ->
                        response.application.toVersionInfos()
                    }
        } else {
            appVersioningApi.getInfosRelease(version)
                    .map { response ->
                        response.application.toVersionInfos()
                    }
        }
    }
}
