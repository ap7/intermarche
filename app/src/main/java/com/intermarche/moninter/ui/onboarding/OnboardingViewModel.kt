package com.intermarche.moninter.ui.onboarding

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableInt
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.R

class OnboardingViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return OnboardingViewModel() as T
    }
}

class OnboardingViewModel : ViewModel() {

    val indicatorVisibility = ObservableBoolean(true)
    val skipButtonVisibility = ObservableBoolean(false)
    val actionWording = ObservableInt(R.string.onboarding_cta_done)

    val actionLiveData = MutableLiveData<OnboardingActions>()

    val dataset = arrayListOf<OnBoardingFragmentViewModel>()

    private var currentPosition = 0
    var currentAction = OnboardingActions.FINISH

    private fun isLastElement() = currentPosition == dataset.size - 1
    private fun getElementAtPos() = dataset[currentPosition]

    fun onClickActionButton() {
        actionLiveData.value = currentAction
    }

    fun onClickSkipButton() {
        actionLiveData.value = OnboardingActions.FINISH
    }

    fun updateCurrentPosition(position: Int) {
        currentPosition = position
        updateObservables()
    }

    private fun updateObservables() {
        currentAction = if (isLastElement()) {
            val totalSlides = dataset.size
            if (totalSlides == 1) {
                indicatorVisibility.set(false)
                skipButtonVisibility.set(true)
            } else {
                skipButtonVisibility.set(false)
                actionWording.set(R.string.onboarding_cta_done)
            }
            OnboardingActions.FINISH
        } else {
            skipButtonVisibility.set(true)
            actionWording.set(R.string.onboarding_cta_next)
            OnboardingActions.NEXT
        }

        // If CTA is set in the model, custom text and behavior
        (getElementAtPos() as? OnBoardingUpdateFragmentViewModel)?.let {
            if (it.ctaText != null && it.ctaDeeplink != null) {
                actionWording.set(it.ctaText)
                currentAction = OnboardingActions.REDIRECTION
                currentAction.dataId = it.ctaDeeplink
            }
        }
    }
}

enum class OnboardingActions(var dataId: Int = 0) {
    FINISH,
    NEXT,
    REDIRECTION
}
