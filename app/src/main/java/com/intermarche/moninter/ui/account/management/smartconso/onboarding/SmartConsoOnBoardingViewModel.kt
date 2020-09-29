package com.intermarche.moninter.ui.account.management.smartconso.onboarding

import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesQuestionnaireRepository
import com.intermarche.moninter.ui.account.management.smartconso.optin.BaseBetaSmartConsoViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber

class SmartConsoOnBoardingViewModel(onlinePreferences: OnlinePreferences, smartConsoPreferencesQuestionnaireRepository: SmartConsoPreferencesQuestionnaireRepository) : BaseBetaSmartConsoViewModel() {
    val nextClicked: MutableLiveData<Unit> = MutableLiveData()
    val skipClicked: MutableLiveData<Unit> = MutableLiveData()
    val themesTexts: ObservableArrayList<AutobindedViewModel> = ObservableArrayList()
    val themesImages: ObservableArrayList<AutobindedViewModel> = ObservableArrayList()
    val skipVisible = ObservableBoolean(true)
    val isFilterEnable = ObservableBoolean(LocalFeatureFlipping.isSmartConsoQuestionnaireFilterEnabled())
    val compositeDisposable = CompositeDisposable().apply {
        this.add(
                smartConsoPreferencesQuestionnaireRepository.getQuestionnaire()
                        .flatMapObservable {
                            Observable.fromIterable(it.themes)
                        }
                        .subscribe({
                            themesTexts.add(SmartConsoThemeItemTextViewModel(theme = it))
                            themesImages.add(SmartConsoThemeImageItemViewModel(theme = it))
                        }, {

                        })
        )
    }


    init {
        Timber.e("Init")
        onlinePreferences.onSmartConsoQuestionnaireOnBoardingShowed()


    }

    fun onNextClicked() {
        nextClicked.value = Unit
    }

    fun onSkip() {
        skipClicked.value = Unit
    }

    override fun onCleared() {
        compositeDisposable.clear()
        super.onCleared()

    }

}


class SmartConsoOnBoardingViewModelFactory(val onlinePreferences: OnlinePreferences, val smartConsoPreferencesQuestionnaireRepository: SmartConsoPreferencesQuestionnaireRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return SmartConsoOnBoardingViewModel(onlinePreferences, smartConsoPreferencesQuestionnaireRepository) as T
    }

}
