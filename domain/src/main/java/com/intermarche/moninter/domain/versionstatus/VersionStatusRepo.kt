package com.intermarche.moninter.domain.versionstatus

import io.reactivex.Single

interface VersionStatusRepo {
    fun getVersionStatus(): Single<VersionStatusModel>
    fun getAppStatusConfig() : Single<AppVersionStatusConfig>
}