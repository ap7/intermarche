package com.intermarche.moninter.ui.account.management

import android.annotation.SuppressLint
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dynatrace.android.agent.Dynatrace
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.account.SignOutInfos
import com.intermarche.moninter.domain.account.SignOutUseCase
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import io.reactivex.disposables.CompositeDisposable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.asFlow
import kotlinx.coroutines.rx2.await
import net.openid.appauth.AppAuthConfiguration
import timber.log.Timber

open class SignOutViewModel(
    private val signOutUseCase: SignOutUseCase,
    val authConfig: AppAuthConfiguration,
    private val luckyCartUseCase: LuckyCartUseCase,
    private val tagManager: TagManager,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel(), DefaultLifecycleObserver {
    protected val compositeDisposable = CompositeDisposable()

    private val _actionShowLogoutTab: MutableSharedFlow<String> =
        MutableSharedFlow(
            extraBufferCapacity = 1,
            onBufferOverflow = BufferOverflow.DROP_OLDEST,
            replay = 0
        )
    val actionShowLogoutTab: SharedFlow<String> = _actionShowLogoutTab

    private val _forceSessionEnd: MutableSharedFlow<Unit> = MutableSharedFlow(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
        replay = 0
    )
    val forceSessionEnd: SharedFlow<Unit> = _forceSessionEnd

    override fun onCreate(owner: LifecycleOwner) {
        super.onCreate(owner)
        viewModelScope.launch(backgroundDispatcher) {
            signOutUseCase.shouldSignOut()
                .asFlow().map {
                    true
                }.catch {
                    emit(false)
                }.collectLatest {
                    if (it) {
                        _forceSessionEnd.emit(Unit)
                    }
                }
        }
    }

    fun getSignOutUrl() = signOutUseCase.getEndSessionUrl()

    @SuppressLint("CheckResult")
    fun doSignOut(notifyObserver: Boolean = true) {
        viewModelScope.launch {
            // order is important getUrl after doSignOut(to send token id before he's erased by doSignOut)
            val signOutUrl = getSignOutUrl()
            val signOutInfos = signOutUseCase.doSignOut().onErrorReturn {
                Timber.w(it)
                SignOutInfos()
            }.await()
            if (notifyObserver) {
                _actionShowLogoutTab.emit(signOutUrl)
            }
            signOutTagsAndAds(signOutInfos)
        }
    }

    // Private
    private fun signOutTagsAndAds(signOutInfos: SignOutInfos) {
        Dynatrace.identifyUser(signOutInfos.rcId)
        luckyCartUseCase.clear()
        tagManager.resetUsabillaCustomVariables()
        tagManager.removeStickersBalances(signOutInfos.stickersBalances)
        tagManager.tagContext.resetBatchAttributesOnSignOut()
    }
}

class SignOutViewModelFactory(
    private val signOutUseCase: SignOutUseCase,
    private val authConfig: AppAuthConfiguration,
    private val luckyCartUseCase: LuckyCartUseCase,
    private val tagManager: TagManager
) {
    fun supply(): SignOutViewModel = SignOutViewModel(
        signOutUseCase = signOutUseCase,
        authConfig = authConfig,
        luckyCartUseCase = luckyCartUseCase,
        tagManager = tagManager
    )
}
