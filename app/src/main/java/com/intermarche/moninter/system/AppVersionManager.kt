package com.intermarche.moninter.system

import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.domain.versioning.AppVersioningRepository
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter

class AppVersionManager(
    private val repository: AppVersioningRepository,
    private val applicationInfo: ApplicationInfo,
) {

    suspend fun observeAppVersionInfo(): Result<AppVersionInfos> =
        repository.getVersionInfos(applicationInfo.versionName).apply {
            this.onSuccess {
                if (it.status == AppVersionInfos.Status.NOT_FOUND) {
                    CrashlyticsExceptionReporter.reportNotFatalException(
                        Throwable(),
                        "AppVersionNotFound",
                    )
                }
            }
        }
}
