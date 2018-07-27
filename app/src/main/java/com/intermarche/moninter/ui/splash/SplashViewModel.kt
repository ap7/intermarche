package com.intermarche.moninter.ui.splash

import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.domain.versioning.AppVersioningRepository
import com.intermarche.moninter.system.ApplicationInfos
import com.intermarche.moninter.tools.log.RemoteLogger
import com.intermarche.moninter.tools.log.logAppVersionNotFound
import io.reactivex.Single

class SplashViewModel(private val repository: AppVersioningRepository,
                      private val userLocalStoreRepository: UserLocalStoreRepository,
                      private val applicationInfos: ApplicationInfos,
                      private val userSession: UserSession,
                      private val remoteLogger: RemoteLogger) {

    val isFreshVisitor: Boolean
        get() = !userSession.isSignedIn() && !userLocalStoreRepository.hasLocalStore()

    fun observeAppVersionInfos(): Single<AppVersionInfos> = repository.getVersionInfos(applicationInfos.versionName)
            .doOnSuccess { appInfos -> if (appInfos.status == AppVersionInfos.Status.NOT_FOUND) remoteLogger.logAppVersionNotFound() }
}
