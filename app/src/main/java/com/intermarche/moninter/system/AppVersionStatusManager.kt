package com.intermarche.moninter.system

import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.domain.versionstatus.Configuration
import com.intermarche.moninter.domain.versionstatus.VersionStatusModel
import com.intermarche.moninter.domain.versionstatus.VersionStatusRepo
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AppVersionStatusManager.ApplicationVersionStatusEnum.BLOCKED
import com.intermarche.moninter.system.AppVersionStatusManager.ApplicationVersionStatusEnum.DEPRECATED
import com.intermarche.moninter.system.AppVersionStatusManager.ApplicationVersionStatusEnum.IN_MAINTENANCE
import com.intermarche.moninter.system.AppVersionStatusManager.ApplicationVersionStatusEnum.NONE
import io.reactivex.Single

class AppVersionStatusManager(private val appVersionStatusRepo: VersionStatusRepo) {

    fun checkAppVersionStatus(): Single<Configuration> {
        return appVersionStatusRepo.getVersionStatus().subscribeOn(ItmSchedulers.io())
            .flatMap { versionStatusModel ->
                appVersionStatusRepo.getAppStatusConfig().map { appVersionStatusConfig ->
                    when (checkConfig(BuildConfig.VERSION_NAME, versionStatusModel)) {
                        IN_MAINTENANCE ->
                            appVersionStatusConfig.maintenance
                                ?: error("maintenance configuration object not found")
                        DEPRECATED ->
                            appVersionStatusConfig.deprecated
                                ?: error("deprecated configuration object not found")
                        BLOCKED ->
                            appVersionStatusConfig.blocked
                                ?: error("blocked configuration object not found")
                        NONE -> error(Exception("No configuration was selected"))
                    }
                }
            }.observeOn(ItmSchedulers.mainThread())
    }

    fun checkConfig(
        currentVersion: String,
        versionStatusModel: VersionStatusModel,
    ): ApplicationVersionStatusEnum {
        return when {
            versionStatusModel.maintenance == "1" -> IN_MAINTENANCE

            versionStatusModel.deprecatedVersions.has(currentVersion) -> DEPRECATED

            versionStatusModel.blockedVersions.has(currentVersion) -> BLOCKED

            else -> NONE
        }
    }

    // App version can contain a suffix, this method checks that the received version is equal or is part of the current version.
    fun List<String?>?.has(version: String): Boolean {
        return this?.firstOrNull { it?.let { version.startsWith(it) } ?: false } != null
    }

    enum class ApplicationVersionStatusEnum {
        IN_MAINTENANCE,
        DEPRECATED,
        BLOCKED,
        NONE,
    }
}
