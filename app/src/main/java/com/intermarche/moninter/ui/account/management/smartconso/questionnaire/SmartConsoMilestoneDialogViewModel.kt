package com.intermarche.moninter.ui.account.management.smartconso.questionnaire

import android.content.Intent
import android.net.Uri
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_QUESTIONNAIRE_100
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_QUESTIONNAIRE_50
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionnaire
import com.intermarche.moninter.domain.score.isAnswered
import com.intermarche.moninter.system.USABILLA_FORM_100_ID_SES_SURVEY
import com.intermarche.moninter.system.USABILLA_FORM_50_ID_SES_SURVEY
import kotlin.math.roundToInt


class SmartConsoMilestoneDialogViewModelFactory {
    fun supply(type: SmartConsoQuestionnaireMilestone, questionnaire: SmartConsoPreferencesQuestionnaire) = SmartConsoMilestoneDialogViewModel(type, questionnaire)
}

class SmartConsoMilestoneDialogViewModel(val type: SmartConsoQuestionnaireMilestone, val questionnaire: SmartConsoPreferencesQuestionnaire) : ViewModel(), LifecycleObserver {

    val buttonBetaClick = MutableLiveData<String>()
    val buttonGoShoppingClick = MutableLiveData<Boolean>()
    val buttonContinueClick = MutableLiveData<Boolean>()
    val buttonBackClick = MutableLiveData<Boolean>()

    private val nbQuestions = questionnaire.smartConsoPreferencesQuestions.count()
    private val questionsAnswered = questionnaire.smartConsoPreferencesQuestions.count { it.isAnswered() }

    val isFinished = type == SmartConsoQuestionnaireMilestone.FINISHED
    val nbQuestionsText = "${questionsAnswered}/$nbQuestions questions"
    val textCta = if (isFinished) R.string.milestone_finished_title_cta else R.string.milestone_continue
    val getHorizontalBiasThumb = (questionsAnswered.toFloat() / nbQuestions.toFloat())
    val isBetaVisible = LocalFeatureFlipping.isSmartConsoQuestionnaireBetaEnabled() && type != SmartConsoQuestionnaireMilestone.FINISHED

    fun percentQuestionsText(): String {
        val percent = (questionsAnswered.toFloat() / nbQuestions.toFloat() * 100f).roundToInt()
        return "$percent%"
    }

    fun goClick() {
        if (type == SmartConsoQuestionnaireMilestone.FINISHED) {
            buttonGoShoppingClick.value = true
        } else {
            buttonContinueClick.value = true
        }
    }

    fun backClick() {
        buttonBackClick.value = true
    }

    fun betaClick() {
        buttonBetaClick.value = if (type == SmartConsoQuestionnaireMilestone.FINISHED) USABILLA_FORM_100_ID_SES_SURVEY else USABILLA_FORM_50_ID_SES_SURVEY
    }

    fun getScreenTrackingValue(): String {
        return if (type == SmartConsoQuestionnaireMilestone.FINISHED) SCREEN_QUESTIONNAIRE_100 else SCREEN_QUESTIONNAIRE_50
    }
}

