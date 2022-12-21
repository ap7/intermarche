package com.intermarche.moninter.domain.versioning

interface AppVersioningRepository {
    suspend fun getVersionInfos(version: String): Result<AppVersionInfos>
}
