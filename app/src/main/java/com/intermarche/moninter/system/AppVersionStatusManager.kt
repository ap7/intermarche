package com.intermarche.moninter.system

import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.domain.versionstatus.Configuration
import com.intermarche.moninter.domain.versionstatus.VersionStatusRepo
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Single

class AppVersionStatusManager(private val appVersionStatusRepo: VersionStatusRepo) {

    fun checkAppVersionStatus(): Single<Configuration> {

        return appVersionStatusRepo.getVersionStatus().subscribeOn(ItmSchedulers.io()).flatMap { versionStatusModel ->
            appVersionStatusRepo.getAppStatusConfig().map { appVersionStatusConfig ->
                when {
                    versionStatusModel.maintenance == "1" -> {
                        appVersionStatusConfig.maintenance
                                ?: error("maintenance configuration object not found")
                    }

                    versionStatusModel.deprecatedVersions?.contains(BuildConfig.VERSION_NAME) == true -> {
                        appVersionStatusConfig.deprecated
                                ?: error("deprecated configuration object not found")
                    }

                    versionStatusModel.blockedVersions?.contains(BuildConfig.VERSION_NAME) == true -> {
                        appVersionStatusConfig.blocked
                                ?: error("blocked configuration object not found")
                    }

                    else -> error(Exception("No configuration was selected"))
                }
            }
        }.observeOn(ItmSchedulers.mainThread())
    }


}