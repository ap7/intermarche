package com.intermarche.moninter.ui.splash

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import com.batch.android.Batch
import com.batch.android.Batch.Messaging
import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.auth.ManageAuthUseCase
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.remoteconfig.OnboardingTemplates.GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.NoOnBoardingToShow
import com.intermarche.moninter.domain.remoteconfig.OnboardingTemplates.GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.ShowInstallOnBoarding
import com.intermarche.moninter.domain.remoteconfig.OnboardingTemplates.GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.ShowUpdateOnBoarding
import com.intermarche.moninter.domain.store.prospectus.ProspectusProviderUseCase
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.MobileNotificationsManager
import com.intermarche.moninter.system.ShortcutToIntentMapper
import com.intermarche.moninter.system.UriToIntentMapper
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.onboarding.OnboardingActivity
import com.intermarche.moninter.ui.welcome.WelcomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.monInterApplication
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import javax.inject.Inject

abstract class BaseAppLauncherActivity(layoutId: Int, remoteConfigFetchEnabled: Boolean = false) : BaseActivity(layoutId, remoteConfigFetchEnabled = remoteConfigFetchEnabled) {
    @Inject lateinit var viewModel: SplashViewModel
    @Inject lateinit var userStoresManager: UserStoresManager
    @Inject lateinit var shopRepository: ShopRepository
    @Inject lateinit var prospectusProviderUseCase: ProspectusProviderUseCase
    @Inject lateinit var userSession: UserSession
    @Inject lateinit var getProductDetailsInteractor: GetProductDetailsInteractor
    @Inject lateinit var productCategoryRepository: ProductCategoryRepository
    @Inject lateinit var favouriteListsRepository: FavouriteListsRepository
    @Inject lateinit var syncer: ShoppingCartSyncer
    @Inject lateinit var userProfile: UserProfile
    @Inject lateinit var notificationsManager: MobileNotificationsManager
    @Inject lateinit var uniqueIdGenerator: UniqueIdGenerator
    @Inject lateinit var manageAuthUseCase: ManageAuthUseCase

    companion object {
        private const val batchAlreadyResetPrefKey = "batch_already_reset"
    }

    private lateinit var batchSharedPefs: SharedPreferences
    var couldLaunchNextActivity: Boolean = true
    val disposable = CompositeDisposable()


    @SuppressLint("CheckResult")
    override fun onCreate(savedInstanceState: Bundle?) {
        Messaging.setDoNotDisturbEnabled(true)
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        uniqueIdGenerator.observeAdvertisingInfo()
                .subscribeOn(ItmSchedulers.io())
                .subscribe({
                           },
                           {
                               Timber.e(it)
                           })
        batchSharedPefs = getSharedPreferences("batch_migration", Context.MODE_PRIVATE)
    }

    fun lunchApp() {
        if (!couldLaunchNextActivity || isCheckVersionServiceEmitting) {
            return
        }
        monInterApplication.initApp()
        shouldShowDidomi = true
        viewModel.deepLink?.let {
            val uriMapper = UriToIntentMapper(this,
                                              userStoresManager,
                                              shopRepository,
                                              prospectusProviderUseCase,
                                              userSession,
                                              getProductDetailsInteractor,
                                              syncer,
                                              productCategoryRepository,
                                              favouriteListsRepository,
                                              userProfile,
                                              notificationsManager,
                                              tagManager,
                                              onlinePreferences)
            try {
                uriMapper.dispatchIntent(Intent(Intent.ACTION_VIEW, it))
            } catch (e: IllegalArgumentException) {
                Timber.e(e, "Invalid deep links")
            } finally {
                viewModel.deepLink = null
                finish()
            }
        } ?: viewModel.shortcut?.let {

            ShortcutToIntentMapper(this, it).redirectionIntent?.let { redirectionIntent ->
                goTo(redirectionIntent)
            }
            viewModel.shortcut = null
            finish()

        } ?: let {
            viewModel.getAppOnboarding()
                    .subscribe({
                                   when (it) {
                                       is NoOnBoardingToShow -> manageRedirectionWhenNoOnboarding()
                                       is ShowInstallOnBoarding -> goTo(OnboardingActivity.createIntent(this, false, it.templatesList), OnboardingActivity.SHOW_ON_BOARDING_REQUEST)
                                       is ShowUpdateOnBoarding -> goTo(OnboardingActivity.createIntent(this, true, it.templatesList), OnboardingActivity.SHOW_ON_BOARDING_REQUEST)
                                   }
                               }, {
                                   Timber.e(it)
                                   manageRedirectionWhenNoOnboarding()
                               })
        }
    }

    override fun onResume() {
        super.onResume()
        if (!batchSharedPefs.getBoolean(batchAlreadyResetPrefKey, false)) {
            Batch.User.editor().clearAttributes().clearTags().save()
            batchSharedPefs.edit().putBoolean(batchAlreadyResetPrefKey, true).apply()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) = when (requestCode) {
        OnboardingActivity.SHOW_ON_BOARDING_REQUEST -> {
            viewModel.dontShowInstallOnBoardingNextTime()
            data?.getStringExtra(OnboardingActivity.ONBOARDING_REDIRECTION_KEY)?.let {
                if (viewModel.isFreshVisitor) {
                    // User is without any store or account.
                    // We store in the companion objet of the home screen the deeplink to trigger it ASAP once there
                    HomeActivity.redirectionNeeded = it
                    goTo(WelcomeActivity.createIntent(this))
                } else {
                    redirect(Uri.parse(it))
                }
                finish()
            } ?: kotlin.run {
                manageRedirectionWhenNoOnboarding()
            }
        }
        else -> super.onActivityResult(requestCode, resultCode, data)
    }

    private fun manageRedirectionWhenNoOnboarding() {
        if (viewModel.isFreshVisitor) {
            goTo(WelcomeActivity.createIntent(this))
        } else {
            goTo(HomeActivity.createIntent(this))
        }
        finish()
    }


    override fun syncWithRemoteConfig(error: Throwable?) {
        super.syncWithRemoteConfig(error)
        if (error != null) {
            disposable += manageAuthUseCase.updateAuthConfig().subscribe({}, {})
        }
    }

    override fun onDestroy() {
        disposable.clear()
        super.onDestroy()
    }

}
