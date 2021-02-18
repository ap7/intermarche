package com.intermarche.moninter.ui.stickers

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.Factory
import com.intermarche.moninter.domain.onboarding.Highlights
import com.intermarche.moninter.domain.onboarding.IsHighlightShownUseCase
import com.intermarche.moninter.domain.stickers.StickersUseCase
import java.security.InvalidParameterException

class StickersViewModel(
    private val isHighlightShownUseCase: IsHighlightShownUseCase,
    private val stickersUseCase: StickersUseCase
) : ViewModel() {

    val isShowManualOnStart get() = isHighlightShownUseCase.canShowHighlight(Highlights.STICKERS_MANUAL)

    // TODO: stub.
    val isNoCampaigns = true

    val actionFinish = MutableLiveData<Boolean>()

    fun onClickBack() {
        actionFinish.value = true
    }

    val childrenViewModelFactory = object : ViewModelProvider.Factory {
        override fun <T : ViewModel?> create(modelClass: Class<T>): T {
            return when (modelClass) {
                StickersManualViewModel::class.java ->
                    StickersManualViewModel(
                            this@StickersViewModel,
                            isHighlightShownUseCase,
                            stickersUseCase,
                            isShowManualOnStart)
                else -> throw InvalidParameterException()
            } as T
        }
    }
}

class StickersViewModelFactory(
    private val isHighlightShownUseCase: IsHighlightShownUseCase,
    private val stickersUseCase: StickersUseCase
): Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return StickersViewModel(isHighlightShownUseCase, stickersUseCase) as T
    }

}
