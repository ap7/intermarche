package com.intermarche.moninter.ui.product

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.consomieux.ReportsNavigationTabs
import io.reactivex.disposables.CompositeDisposable

class GaugeExplanationViewModelFactory() {
    fun supply(currentTab: ReportsNavigationTabs) = GaugeExplanationViewModel(currentTab)
}

class GaugeExplanationViewModel(private val currentTab: ReportsNavigationTabs) : ViewModel() {
    val compositeDisposable = CompositeDisposable()
    val closeDialogClicked = MutableLiveData<Boolean>()

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    fun onCloseDialogClicked() {
        closeDialogClicked.value = true
    }

    fun getTitleDialog() = currentTab.tabExplanation.titleId

    fun getFirstTitle() = currentTab.tabExplanation.headerId

    fun getFirstMessage() = currentTab.tabExplanation.messageId

    fun getSecondMessage() = currentTab.tabExplanation.secondMessageId

}
