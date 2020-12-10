package com.intermarche.moninter.ui.account.management.smartconso.recap


import android.animation.Animator
import android.animation.Animator.AnimatorListener
import android.animation.ValueAnimator
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.databinding.Observable
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableFloat
import androidx.databinding.ObservableInt
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.OnLifecycleEvent
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.data.network.ServiceNotFoundException
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferences
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesQuestionnaireRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.account.management.smartconso.optin.BaseSmartConsoOptinViewModel
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoOptinViewModel
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.ONBORDING
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.OPTIN
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.QUESTIONNAIRE
import com.intermarche.moninter.utils.isNullOrEmpty
import io.reactivex.Completable
import io.reactivex.android.schedulers.AndroidSchedulers
import timber.log.Timber
import kotlin.math.roundToInt
import kotlin.properties.Delegates

class SmartConsoOptinViewModelFactory(private val accountService: AccountService,
                                      val userProfile: UserProfile,
                                      val onlinePreferences: OnlinePreferences,
                                      private val smartConsoPreferncesRepository: SmartConsoPreferencesRepository,
                                      private val questionnairePreferencesRepository: SmartConsoPreferencesQuestionnaireRepository,
                                      val androidResources: AndroidResources) {
    fun supplyRecapView() = SmartConsoRecapViewModel(accountService, userProfile, onlinePreferences, smartConsoPreferncesRepository, questionnairePreferencesRepository, androidResources)
    fun supplyOptinView() = SmartConsoOptinViewModel(accountService, userProfile, onlinePreferences)

}

class SmartConsoRecapViewModel(accountService: AccountService,
                               userProfile: UserProfile,
                               onlinePreferences: OnlinePreferences,
                               private val smartConsoPreferencesRepository: SmartConsoPreferencesRepository,
                               private val questionnairePreferencesRepository: SmartConsoPreferencesQuestionnaireRepository,
                               val androidResources: AndroidResources) : BaseSmartConsoOptinViewModel(accountService, userProfile, onlinePreferences = onlinePreferences), LifecycleObserver {

    private var questionnaireId = 0
    val thumbAnimation: MutableLiveData<Float> = MutableLiveData()
    val visibleAfterAnimation: ObservableFloat = ObservableFloat(0F)
    val preferencesDeletedComplete: MutableLiveData<Boolean> = MutableLiveData()
    val preferencesDeletedFailed: MutableLiveData<Pair<Throwable, Boolean>> = MutableLiveData()
    val optinSwitchVisible: ObservableBoolean = ObservableBoolean(false)
    val optinStatus: MutableLiveData<Boolean> = MutableLiveData()
    val visibilityProgressBar: ObservableBoolean = ObservableBoolean(false)
    val questionnaireStateObservable: MutableLiveData<QUESTIONNAIRE_STATE> = MutableLiveData()

    val questionnaireState = ObservableField<QUESTIONNAIRE_STATE>()
    val titleScreen: ObservableInt = ObservableInt(R.string.smart_conso_start_questionnaire)


    init {
        questionnaireState.addOnPropertyChangedCallback(object : Observable.OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                questionnaireState.get()?.let {
                    questionnaireStateObservable.value = it
                    titleScreen.set(it.titleScreenId)
                    visibilityProgressBar.set(it.showProgressBar)


                }
            }
        })
    }

    private var answeredQuestion by Delegates.observable<Int>(0) { _, _, newValue ->
        progressionText.set(androidResources.getString(R.string.smart_progession_text, newValue.toString(), max.get().toString()))
        val progressionFloat = newValue.toFloat()
        val maxFloat = max.get().toFloat()
        val ratio = progressionFloat / maxFloat
        ValueAnimator.ofFloat(currentRatio, ratio).apply {
            addUpdateListener { valueAnimator ->
                (valueAnimator.animatedValue as? Float)?.let {
                    progressionPercent.set("${(it * 100).roundToInt()} %")
                    thumbAnimation.postValue(it)
                }
                addListener(object : AnimatorListener {
                    override fun onAnimationRepeat(animation: Animator?) {

                    }

                    override fun onAnimationEnd(animation: Animator?) {
                        currentRatio = ratio
                    }

                    override fun onAnimationCancel(animation: Animator?) {
                    }

                    override fun onAnimationStart(animation: Animator?) {
                    }

                })
            }
            this.duration = 400
            this.interpolator = AccelerateDecelerateInterpolator()
            start()
        }

    }

    val max = ObservableInt(1)
    val loadingAnswers: ObservableBoolean = ObservableBoolean(true)
    var firstReload = true
    val progressionPercent: ObservableString = ObservableString("0%")
    val progressionText: ObservableString = ObservableString("")
    var smartConsoPreferences: SmartConsoPreferences? = null
    var currentRatio = 0F
    private var startAnimationEnd = false

    fun onStartAnimationEnd() {
        ValueAnimator.ofFloat(0.0F, 1.0F).apply {
            addUpdateListener {
                val alpha = it.animatedValue
                if (alpha is Float) {
                    visibleAfterAnimation.set(alpha)
                } else {
                    visibleAfterAnimation.set(1.0F)
                }
            }
            start()

        }
        startAnimationEnd = true
        getRemoteData()

    }

    private var numberOfMandatoryQuestion: Int = 0
    private fun getRemoteData() {
        if (!startAnimationEnd) return
        userProfile.getAuthProfile()?.accountId?.let { accountId ->
            if (firstReload) {
                loadingAnswers.set(true)
                firstReload = false
            }
            compositeDisposable.add(questionnairePreferencesRepository.getQuestionnaire()
                                            .map { smartConsoPreferencesQuestionnaire ->
                                                questionnaireId = smartConsoPreferencesQuestionnaire.questionnaireId
                                                max.set(smartConsoPreferencesQuestionnaire.smartConsoPreferencesQuestions.size)
                                                numberOfMandatoryQuestion = smartConsoPreferencesQuestionnaire.smartConsoPreferencesQuestions.filter { it.mandatory }.count()
                                            }
                                            .flatMap {
                                                smartConsoPreferencesRepository.getSmartConsoPreferencesResponse(accountId = accountId, questionnaireId = questionnaireId)

                                            }
                                            .subscribeOn(ItmSchedulers.io())
                                            .observeOn(AndroidSchedulers.mainThread())
                                            .map {
                                                smartConsoPreferences = it
                                                return@map it.answers?.size ?: 0
                                            }
                                            .onErrorReturn {
                                                smartConsoPreferences = null
                                                return@onErrorReturn 0
                                            }
                                            .subscribe({
                                                           questionnaireState.set(when (it) {
                                                                                      0 -> QUESTIONNAIRE_STATE.START_QUESTIONNAIRE
                                                                                      in 1 until numberOfMandatoryQuestion -> QUESTIONNAIRE_STATE.MANDATORY_STILL_UNANSWERED
                                                                                      max.get() -> QUESTIONNAIRE_STATE.END_QUESTIONNAIRE
                                                                                      else -> QUESTIONNAIRE_STATE.CONTINUE_QUESTIONNAIRE
                                                                                  })
                                                           loadingAnswers.set(false)
                                                           answeredQuestion = it
                                                       }, {
                                                           loadingAnswers.set(false)
                                                           Timber.e(it.toString())
                                                       }))
        }
    }


    fun onUpdatePreferencesClicked() {
        redirectionLiveData.value = getRedirection()
    }


    fun deleteSmartConsoPreferences(updateOptin: Boolean = true) {
        loading.set(true)
        if (smartConsoPreferences?.answers.isNullOrEmpty()) {
            if (updateOptin) updateOptinSmartConso(false)
        } else {
            val accountId = userProfile.getAuthProfile()?.accountId
            compositeDisposable.add(if (accountId == null) {
                Completable.error(NoAccountFound())
            } else {
                smartConsoPreferencesRepository.deletePreferences(accountId, questionnaireId)
            }.subscribeOn(ItmSchedulers.io())
                                            .observeOn(AndroidSchedulers.mainThread())
                                            .subscribe({
                                                           loading.set(false)
                                                           smartConsoPreferences = null
                                                           answeredQuestion = 0
                                                           visibilityProgressBar.set(false)
                                                           questionnaireState.set(QUESTIONNAIRE_STATE.START_QUESTIONNAIRE)
                                                           if (updateOptin) updateOptinSmartConso(false)
                                                           preferencesDeletedComplete.postValue(true)
                                                       }, {
                                                           loading.set(false)
                                                           if (!(it is ServiceNotFoundException)) {
                                                               preferencesDeletedFailed.postValue(Pair(it, updateOptin))
                                                           }
                                                       }))
        }
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
    fun updateStatus() {
        val isOptin = getOptin()
        optinStatus.value = isOptin
        optinSwitchVisible.set(onlinePreferences.isSmartConsoConsetShowed() || isOptin)
        getRemoteData()
    }


    fun onFaqClicked() {
        redirectionLiveData.value = SmartConsoRedirection.FAQ
    }


    private fun getRedirection(): SmartConsoRedirection {
        return if (!getOptin()) {
            OPTIN
        } else {
            if (!onlinePreferences.isSmartConsoQuestionnaireOnBoardingShowed()) {
                ONBORDING
            } else {
                QUESTIONNAIRE
            }
        }
    }

    fun hasPreferences(): Boolean = answeredQuestion > 0
}


class NoAccountFound() : Throwable()

enum class QUESTIONNAIRE_STATE(val screenName: String, val eventLabel: String, val ctaStringId: Int, val titleScreenId: Int, val showProgressBar: Boolean) {
    START_QUESTIONNAIRE(TagManager.SCREEN_RECAP_SMART_CONSO_START_QUESTIONNAIRE, TagManager.SCREEN_RECAP_SMART_CONSO_START_QUESTIONNAIRE_EVENT_LABEL, R.string.smart_conso_start_questionnaire, titleScreenId = R.string.questionnaire_start_title, showProgressBar = false),
    MANDATORY_STILL_UNANSWERED(TagManager.SCREEN_RECAP_SMART_CONSO_CONTINUE_QUESTIONNAIRE, TagManager.SCREEN_RECAP_SMART_CONSO_CONTINUE_QUESTIONNAIRE_EVENT_LABEL, R.string.smart_conso_continu_questionnaire, R.string.questionnaire_continue_before_mandatory_title, false),
    CONTINUE_QUESTIONNAIRE(TagManager.SCREEN_RECAP_SMART_CONSO_CONTINUE_QUESTIONNAIRE, TagManager.SCREEN_RECAP_SMART_CONSO_CONTINUE_QUESTIONNAIRE_EVENT_LABEL, R.string.smart_conso_continu_questionnaire, R.string.questionnaire_continue_after_mandatory_title, true),
    END_QUESTIONNAIRE(TagManager.SCREEN_RECAP_SMART_CONSO_END_QUESTIONNAIRE, TagManager.SCREEN_RECAP_SMART_CONSO_END_QUESTIONNAIRE_EVENT_LABEL, R.string.smart_conso_modify_questionnaire, R.string.questionnaire_completed_title, false)
}
