package com.intermarche.moninter.ui.splash

import com.intermarche.moninter.data.network.NotFoundException
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.domain.versioning.AppVersioningRepository
import com.intermarche.moninter.system.ApplicationInfos
import com.intermarche.moninter.tools.log.RemoteLogger
import com.intermarche.moninter.tools.log.logAppVersionNotFound
import io.reactivex.Single

class SplashViewModel(private val repository: AppVersioningRepository,
                      private val applicationInfos: ApplicationInfos,
                      private val localPreferences: LocalPreferences,
                      private val userSession: UserSession,
                      private val remoteLogger: RemoteLogger) {

    val isFreshVisitor: Boolean
        get() = !userSession.isLoggedIn() && !localPreferences.containsDriveStore()

    fun observeAppVersionInfos(): Single<AppVersionInfos> = repository.getVersionInfos(applicationInfos.versionName)
            .doOnError { error -> if (error is NotFoundException) remoteLogger.logAppVersionNotFound() }
}