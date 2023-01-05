package com.intermarche.moninter.ui.splash

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.onboarding.IsFreshVisitorUseCase
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.GetRemoteOnboardingTemplatesUseCase
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType
import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.domain.versionstatus.Configuration
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.featureflipping.FeatureFlippingRepository
import com.intermarche.moninter.system.AppVersionManager
import com.intermarche.moninter.system.AppVersionStatusManager
import com.intermarche.moninter.ui.splash.view.SplashScreenActivity.Companion.SPLASH_DELAY
import com.intermarche.moninter.utils.runSuspendCatching
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.rx2.await
import kotlinx.coroutines.rx2.awaitSingle
import kotlinx.coroutines.withContext
import timber.log.Timber

@Suppress("LongParameterList")
class SplashViewModelFactory(
    private val appVersionManager: AppVersionManager,
    private val appVersionStatusManager: AppVersionStatusManager,
    private val userProfile: UserProfile,
    private val remoteOnboardingTemplatesUseCase: GetRemoteOnboardingTemplatesUseCase,
    private val remoteConfigContract: RemoteConfigContract,
    private val isFreshVisitorUseCase: IsFreshVisitorUseCase,
    private val featureFlippingRepository: FeatureFlippingRepository,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SplashViewModel(
            appVersionManager,
            userProfile,
            remoteOnboardingTemplatesUseCase,
            remoteConfigContract,
            appVersionStatusManager,
            isFreshVisitorUseCase,
            featureFlippingRepository,
            backgroundDispatcher
        ) as T
    }
}

@Suppress("LongParameterList")
class SplashViewModel(
    private val appVersionManager: AppVersionManager,
    private val userProfile: UserProfile,
    private val remoteOnboardingTemplatesUseCase: GetRemoteOnboardingTemplatesUseCase,
    private val remoteConfigContract: RemoteConfigContract,
    private val appVersionStatusManager: AppVersionStatusManager,
    private val isFreshVisitorUseCase: IsFreshVisitorUseCase,
    private val featureFlippingRepository: FeatureFlippingRepository,
    private val backgroundDispatcher: CoroutineDispatcher
) : ViewModel() {

    var deepLink: Uri? = null
    var shortcut: String? = null

    suspend fun isFreshVisitor(): Boolean {
        return withContext(backgroundDispatcher) {
            isFreshVisitorUseCase.execute()
        }
    }

    suspend fun observeAppVersionInfo(): Result<AppVersionInfos> =
        appVersionManager.observeAppVersionInfo()

    private val _appVersionInfos:
        MutableStateFlow<Pair<Result<AppVersionInfos>?, Result<Configuration>?>?> =
            MutableStateFlow(null)
    val appVersionInfos: StateFlow<Pair<Result<AppVersionInfos>?, Result<Configuration>?>?> =
        _appVersionInfos

    suspend fun getUserCardNumber() = withContext(backgroundDispatcher) {
        userProfile.getAccount()?.loyaltyCard?.cardNumber
    }

    suspend fun getAppOnboarding(): Result<OnBoardingResultType> {
        return withContext(backgroundDispatcher) {
            runSuspendCatching {
                remoteOnboardingTemplatesUseCase.getAppOnboarding(
                    BuildConfig.VERSION_CODE.toString(),
                    BuildConfig.HEADER_VERSION
                ).await()
            }
        }
    }

    suspend fun doSplashScreen() {
        withContext(backgroundDispatcher) {
            val isRemoteConfigFetched = remoteConfigContract.fetchRemoteConfigDataBlocking()

            val features =
                featureFlippingRepository.fetchAppFeatures().onErrorReturn { FeatureFlippingConfig.defaultValues }
                    .awaitSingle()
            FeatureFlippingLocal.initAppFeaturesList(features)
            Timber.d("fetchRemoteConfigDataBlocking $isRemoteConfigFetched")
            delay(SPLASH_DELAY)
            _appVersionInfos.update {
                if (!FeatureFlippingConfig.isAppVersionStatusCheckEnabled()) {
                    Pair(observeAppVersionInfo(), null)
                } else {
                    Pair(
                        null,
                        runSuspendCatching {
                            appVersionStatusManager.checkAppVersionStatus().await()
                        }
                    )
                }
            }
        }
    }
}
