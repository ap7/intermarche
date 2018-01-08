package com.intermarche.moninter.domain.versioning

import io.reactivex.Single


interface AppVersioningRepository {
    fun getVersionInfos(version: String): Single<AppVersionInfos>
}
