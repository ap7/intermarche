package com.intermarche.moninter.ui.account.management

import android.annotation.SuppressLint
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import com.dynatrace.android.agent.Dynatrace
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.account.SignOutInfos
import com.intermarche.moninter.domain.account.SignOutUseCase
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.event.EmptyLiveEvent
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import net.openid.appauth.AppAuthConfiguration
import timber.log.Timber

open class SignOutViewModel(
    private val signOutUseCase: SignOutUseCase,
    val authConfig: AppAuthConfiguration,
    private val luckyCartUseCase: LuckyCartUseCase,
    private val tagManager: TagManager,
    private val tagContext: TagContext,
) : ViewModel(), DefaultLifecycleObserver {
    protected val compositeDisposable = CompositeDisposable()

    val endSessionUrl get() = signOutUseCase.getEndSessionUrl()

    val actionShowLogoutTab = EmptyLiveEvent()

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        setNeedReloggingObservable()
    }

    fun setNeedReloggingObservable() {
        compositeDisposable += signOutUseCase.shouldSignOut()
            .subscribe({
                doSignOut()
            }, {
                Timber.e(it)
            })
    }

    @SuppressLint("CheckResult")
    fun doSignOut() {
        compositeDisposable += signOutUseCase.doSignOut()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                signOutTagsAndAds(it)
                actionShowLogoutTab.pushEvent()
            }, { error ->
                signOutTagsAndAds(SignOutInfos())
                actionShowLogoutTab.pushEvent()
                Timber.w(error)
            })
    }

    override fun onPause(owner: LifecycleOwner) {
        super.onPause(owner)
        clearNeedReloggingObservable()
    }

    fun clearNeedReloggingObservable() {
        compositeDisposable.clear()
    }

    // Private
    private fun signOutTagsAndAds(signOutInfos: SignOutInfos) {
        Dynatrace.identifyUser(signOutInfos.rcId)
        luckyCartUseCase.clear()
        tagManager.resetUsabillaCustomVariables()
        tagManager.removeStickersBalances(signOutInfos.stickersBalances)
        tagContext.resetBatchAttributesOnSignOut()
        tagContext.getDataLayer()
    }
}

class SignOutViewModelFactory(
    private val signOutUseCase: SignOutUseCase,
    private val authConfig: AppAuthConfiguration,
    private val luckyCartUseCase: LuckyCartUseCase,
    private val tagManager: TagManager,
    private val tagContext: TagContext,
) {
    fun supply(): SignOutViewModel = SignOutViewModel(
        signOutUseCase = signOutUseCase,
        authConfig = authConfig,
        luckyCartUseCase = luckyCartUseCase,
        tagManager = tagManager,
        tagContext = tagContext
    )
}
