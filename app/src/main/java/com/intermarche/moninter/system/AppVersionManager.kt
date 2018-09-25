package com.intermarche.moninter.system

import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.domain.versioning.AppVersioningRepository
import com.intermarche.moninter.tools.log.RemoteLogger
import com.intermarche.moninter.tools.log.logAppVersionNotFound
import io.reactivex.Single

class AppVersionManager(private val repository: AppVersioningRepository,
                        private val applicationInfo: ApplicationInfo,
                        private val remoteLogger: RemoteLogger) {

    fun observeAppVersionInfo(): Single<AppVersionInfos> = repository.getVersionInfos(applicationInfo.versionName)
            .doOnSuccess { appInfo -> if (appInfo.status == AppVersionInfos.Status.NOT_FOUND) remoteLogger.logAppVersionNotFound() }
}