package com.intermarche.moninter.data.network.versioning

import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.domain.versioning.AppVersioningRepository
import com.intermarche.moninter.utils.runSuspendCatching
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NetworkAppVersioningRepository(
    private val appVersioningApi: AppVersioningApi,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) :
    AppVersioningRepository {
    override suspend fun getVersionInfos(version: String): Result<AppVersionInfos> {
        return withContext(backgroundDispatcher) {
            runSuspendCatching {
                appVersioningApi.getInfos(version).application.toVersionInfos()
            }
        }
    }
}
