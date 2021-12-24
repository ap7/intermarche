package com.intermarche.moninter.ui.onboarding

import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.tools.databinding.ObservableString

class OnboardingViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return OnboardingViewModel() as T
    }
}

class OnboardingViewModel : ViewModel() {

    val indicatorVisibility = ObservableBoolean(false)
    val skipButtonVisibility = ObservableBoolean(false)
    val actionWording = ObservableString("")
    val skipButtonWording = ObservableString("")

    val actionLiveData = MutableLiveData<OnboardingActions>()

    val dataset = arrayListOf<OnBoardingFragmentViewHolder>()

    private var currentPosition = 0
    var currentAction = OnboardingActions.FINISH
    var currentSecondaryAction = OnboardingActions.FINISH

    private fun isLastElement() = currentPosition == dataset.size - 1
    private fun getElementAtPos() = dataset[currentPosition]

    fun updateDataset(items: List<OnBoardingFragmentViewHolder>) {
        dataset.addAll(items)
        indicatorVisibility.set(dataset.size > 1)
    }

    fun onClickActionButton() {
        actionLiveData.value = currentAction
    }

    fun onClickSkipButton() {
        actionLiveData.value = currentSecondaryAction
    }

    fun updateCurrentPosition(position: Int) {
        currentPosition = position
        updateObservables()
    }

    private fun updateObservables() {
        val currentElement = getElementAtPos() as? OnBoardingFragmentViewHolder
        currentElement?.secondCta?.let { skipButton ->
            if (isLastElement() &&
                currentElement.firstCta?.deeplink.isNullOrBlank()
            ) {
                skipButtonVisibility.set(false)
            } else {
                skipButtonVisibility.set(true)
                skipButtonWording.set(skipButton.label)
                currentSecondaryAction = OnboardingActions.FINISH
            }
        } ?: kotlin.run {
            skipButtonVisibility.set(false)
        }

        currentElement?.firstCta?.let {
            actionWording.set(it.label)
            it.deeplink?.let { deepLink ->
                currentAction = OnboardingActions.REDIRECTION
                currentAction.dataId = deepLink
            } ?: kotlin.run {
                currentAction = if (isLastElement()) {
                    OnboardingActions.FINISH
                } else OnboardingActions.NEXT
            }
        }
    }
}

enum class OnboardingActions(var dataId: String? = null) {
    FINISH,
    NEXT,
    REDIRECTION
}
