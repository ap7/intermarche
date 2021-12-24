package com.intermarche.moninter.system

import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.domain.versioning.AppVersioningRepository
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import io.reactivex.Single

class AppVersionManager(
    private val repository: AppVersioningRepository,
    private val applicationInfo: ApplicationInfo
) {

    fun observeAppVersionInfo(): Single<AppVersionInfos> =
        repository.getVersionInfos(applicationInfo.versionName)
            .doOnSuccess { appInfo ->
                if (appInfo.status == AppVersionInfos.Status.NOT_FOUND) CrashlyticsExceptionReporter.reportNotFatalException(
                    Throwable(),
                    "AppVersionNotFound"
                )
            }
}
