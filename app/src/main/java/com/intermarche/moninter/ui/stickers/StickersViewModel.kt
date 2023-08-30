package com.intermarche.moninter.ui.stickers

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.Factory
import com.intermarche.moninter.R
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.onboarding.Highlights
import com.intermarche.moninter.domain.onboarding.IsHighlightShownUseCase
import com.intermarche.moninter.domain.stickers.StickersOperation
import com.intermarche.moninter.domain.stickers.StickersUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.event.EmptyLiveEvent
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.LoaderAutobindedViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import java.security.InvalidParameterException

class StickersViewModel(
    private val isHighlightShownUseCase: IsHighlightShownUseCase,
    private val stickersUseCase: StickersUseCase,
    private val filterOperationCode: String?,
    private val tagManager: TagManager,
) : ViewModel() {

    val actionShowOnboarding = EmptyLiveEvent()

    val isShowManualOnStart get() = isHighlightShownUseCase.canShowHighlight(
        Highlights.STICKERS_MANUAL,
    )

    fun hasSeenOnboarding() {
        isHighlightShownUseCase.hasSeenHighlight(Highlights.STICKERS_HIGHLIGHT_ONBOARDING)
    }

    var highlightBalanceDesc = R.string.stickers_highlights_balance_nopilot

    val stickers = MutableLiveData<List<AutobindedViewModel>>(listOf(LoaderAutobindedViewModel()))

    val actionFinish = MutableLiveData<Boolean>()
    val actionOpenUrl = LiveEvent<String>()
    val actionGoToShop = LiveEvent<String>()
    val actionGoToShare = LiveEvent<StickersOperation>()
    val toast = LiveEvent<Int>()

    fun onClickBack() {
        actionFinish.value = true
    }

    val childrenViewModelFactory = object : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return when (modelClass) {
                StickersManualViewModel::class.java ->
                    StickersManualViewModel(
                        this@StickersViewModel,
                        stickersUseCase,
                        isShowManualOnStart,
                    )
                else -> throw InvalidParameterException()
            } as T
        }
    }

    fun openUrl(url: String) {
        actionOpenUrl.pushEvent(url)
    }

    fun goToShop(shopId: String) {
        actionGoToShop.pushEvent(shopId)
    }

    fun goToShare(operation: StickersOperation) {
        actionGoToShare.pushEvent(operation)
    }

    fun refreshBalances() {
        compositeDisposable += stickersUseCase.refreshBalances()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(::displayOperations, ::displayError)
    }

    fun hasSeenManual() {
        isHighlightShownUseCase.hasSeenHighlight(Highlights.STICKERS_MANUAL)
        if (isHighlightShownUseCase.canShowHighlight(
                Highlights.STICKERS_HIGHLIGHT_ONBOARDING,
            )
        ) {
            actionShowOnboarding.pushEvent()
        }
    }

    // Lifecycle
    private val compositeDisposable = CompositeDisposable()

    private fun displayOperations(operations: List<StickersOperation>) {
        val operationsToDisplay = if (filterOperationCode != null) {
            operations.filter { it.code == filterOperationCode }
        } else {
            operations
        }

        if (operationsToDisplay.isNotEmpty()) {
            stickers.value = operationsToDisplay.map {
                StickersItemViewModel(it, this, tagManager = tagManager)
            }
        } else {
            stickers.value = listOf(
                EmptyStateViewModel(
                    titleRes = R.string.stickers_nocampaign_title,
                    imageRes = drawable.img_stickers_fid,
                    infoRes = R.string.stickers_nocampaign_desc,
                    actions = emptyList(),
                ),
            )
        }
    }

    private fun displayError(throwable: Throwable) {
        Timber.e(throwable)
        stickers.value = listOf(
            EmptyStateViewModel(
                titleRes = throwable.toCommonErrorStringRes(),
                imageRes = drawable.img_warning_connect,
                actions = emptyList(),
            ),
        )
    }

    init {
        compositeDisposable += stickersUseCase.isPilotPdv()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ isPilotPdv ->
                highlightBalanceDesc = if (isPilotPdv) {
                    R.string.stickers_highlights_balance
                } else {
                    R.string.stickers_highlights_balance_nopilot
                }
            }, { Timber.e(it) })

        compositeDisposable += stickersUseCase.getOperations()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(::displayOperations, ::displayError)
    }
}

class StickersViewModelFactoryBuilder(
    private val isHighlightShownUseCase: IsHighlightShownUseCase,
    private val stickersUseCase: StickersUseCase,
    private val tagManager: TagManager,
) {
    fun build(operationCode: String?): Factory {
        return object : Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return StickersViewModel(
                    isHighlightShownUseCase,
                    stickersUseCase,
                    operationCode,
                    tagManager,
                ) as T
            }
        }
    }
}
