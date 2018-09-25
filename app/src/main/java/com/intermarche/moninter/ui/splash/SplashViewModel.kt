package com.intermarche.moninter.ui.splash

import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.system.AppVersionManager
import io.reactivex.Single

class SplashViewModel(private val appVersionManager: AppVersionManager,
                      private val userLocalStoreRepository: UserLocalStoreRepository,
                      private val userSession: UserSession) {

    val isFreshVisitor: Boolean
        get() = !userSession.isSignedIn() && !userLocalStoreRepository.hasLocalStore()

    fun observeAppVersionInfo(): Single<AppVersionInfos> = appVersionManager.observeAppVersionInfo()
}