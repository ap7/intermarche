package com.intermarche.moninter.ui.onboarding

import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.onboarding.IsFreshVisitorUseCase
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.OnboardingTemplates
import com.intermarche.moninter.tools.databinding.ObservableString
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class OnboardingViewModelFactory(
    private val isFreshVisitorUseCase: IsFreshVisitorUseCase,
    private val userProfile: UserProfile,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return OnboardingViewModel(isFreshVisitorUseCase, userProfile) as T
    }
}

class OnboardingViewModel(
    private val isFreshVisitorUseCase: IsFreshVisitorUseCase,
    private val userProfile: UserProfile,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    val indicatorVisibility = ObservableBoolean(false)
    val skipButtonVisibility = ObservableBoolean(false)
    val isLoading: ObservableBoolean = ObservableBoolean(false)
    val actionWording = ObservableString("")
    val skipButtonWording = ObservableString("")

    val actionLiveData = MutableLiveData<OnboardingActions>()

    private var dataset: List<OnBoardingFragmentViewHolder> = emptyList()

    private var currentPosition = 0
    var currentAction = OnboardingActions.FINISH
    var currentSecondaryAction = OnboardingActions.FINISH

    private fun isLastElement() = currentPosition == dataset.size - 1
    private fun getElementAtPos() = dataset[currentPosition]

    suspend fun isFreshVisitor(): Boolean {
        return withContext(backgroundDispatcher) {
            isFreshVisitorUseCase.execute()
        }
    }

    suspend fun dontShowInstallOnBoardingNextTime() {
        withContext(backgroundDispatcher) {
            userProfile.shouldShowOnboarding(false)
        }
    }

    suspend fun getDatasetFromState(
        templates: ArrayList<OnboardingTemplates.PageTemplate>,
        isUpdate: Boolean,
    ): List<OnBoardingFragmentViewHolder> {
        return withContext(backgroundDispatcher) {
            dataset = templates.map {
                OnBoardingFragmentViewHolder(
                    it.image,
                    it.title,
                    it.description,
                    it.firstCta,
                    it.secondCta,
                    isUpdate,
                )
            }

            indicatorVisibility.set(dataset.size > 1)
            updateObservables()
            dataset
        }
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
                } else {
                    OnboardingActions.NEXT
                }
            }
        }
    }
}

enum class OnboardingActions(var dataId: String? = null) {
    FINISH,
    NEXT,
    REDIRECTION,
}
