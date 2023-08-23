package com.intermarche.moninter.data.network.versionstatus

import com.google.gson.Gson
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.versionstatus.AppVersionStatusConfig
import com.intermarche.moninter.domain.versionstatus.VersionStatusModel
import com.intermarche.moninter.domain.versionstatus.VersionStatusRepo
import io.reactivex.Single

class VersionStatusRepoImpl(
    private val versionStatusApi: VersionStatusApi,
    private val remoteConfigContract: RemoteConfigContract,
) : VersionStatusRepo {

    companion object {
        const val APP_VERSION_STATUS_REMOTE_KEY = "AppStatus"
    }

    override fun getVersionStatus(): Single<VersionStatusModel> {
        return versionStatusApi.getAppVersionStatus().map { it.toVersionStatusModel() }
    }

    override fun getAppStatusConfig(): Single<AppVersionStatusConfig> {
        return remoteConfigContract.getRemoteConfigString(APP_VERSION_STATUS_REMOTE_KEY).map {
            Gson().fromJson(it, AppVersionStatusConfig::class.java)
        }.firstOrError()
    }
}
