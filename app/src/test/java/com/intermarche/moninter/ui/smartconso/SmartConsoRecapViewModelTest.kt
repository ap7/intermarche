package com.intermarche.moninter.ui.smartconso

import android.content.SharedPreferences
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.score.SmartConsoPreferencesAnsweredValue
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestion
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionStyleType
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionnaire
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferences
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesQuestionnaireRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.account.Data
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection
import com.intermarche.moninter.ui.account.management.smartconso.recap.QuestionnaireState
import com.intermarche.moninter.ui.account.management.smartconso.recap.SmartConsoRecapViewModel
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
import io.reactivex.Single
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import kotlin.random.Random

@RunWith(MockitoJUnitRunner::class)
class SmartConsoRecapViewModelTest {

    @Mock
    lateinit var userProfile: UserProfile

    @Mock
    lateinit var accountService: AccountService

    @Mock
    lateinit var onlinePreferences: OnlinePreferences

    @Mock
    lateinit var smartConsoPreferncesRepository: SmartConsoPreferencesRepository

    @Mock
    lateinit var questionnairePreferencesRepository: SmartConsoPreferencesQuestionnaireRepository

    @Mock
    lateinit var androidResources: AndroidResources

    @Mock
    lateinit var accountInteractor: SyncAccountInteractor

    @Mock
    lateinit var mockPreferences: SharedPreferences

    @Mock
    lateinit var tagContext: TagContext

    @Mock
    lateinit var tagManager: TagManager

    lateinit var viewModel: SmartConsoRecapViewModel
    val authProfile = AuthProfile(accountId = "1234")
    val account = Data.baseAccount

    @JvmField
    @Rule
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @Before
    fun setup() {
        ItmSchedulers.initForTests()

        FeatureFlippingLocal.init(mockPreferences)
        given(userProfile.getAuthProfile()).willAnswer { authProfile }
        given(accountInteractor.doSync()).willAnswer { Completable.complete() }
        viewModel = SmartConsoRecapViewModel(
            accountService,
            userProfile,
            onlinePreferences,
            smartConsoPreferncesRepository,
            questionnairePreferencesRepository,
            androidResources,
            accountInteractor,
            tagContext,
            tagManager,
            mock(),
        )
    }

    @Test
    fun should_optin_staut_be_update_with_optin_ses() {
        given(userProfile.getAccount()).willAnswer { account }
        Truth.assertThat(viewModel.getOptin()).isFalse()

        given(userProfile.getAccount()).willAnswer {
            account.copy(
                optins = Account.Optins(
                    smartConso = false,
                    email = null,
                    shareDetails = null,
                    emailItm = null,
                    emailPartner = null,
                    groupement = null,
                    mail = null,
                    phone = null,
                    sms = null,
                    smsItm = null,
                    smsPartner = null,
                ),
            )
        }
        Truth.assertThat(viewModel.getOptin()).isFalse()

        given(userProfile.getAccount()).willAnswer {
            account.copy(
                optins = Account.Optins(
                    smartConso = true,
                    email = null,
                    shareDetails = null,
                    emailItm = null,
                    emailPartner = null,
                    groupement = null,
                    mail = null,
                    phone = null,
                    sms = null,
                    smsItm = null,
                    smsPartner = null,
                ),
            )
        }
        Truth.assertThat(viewModel.getOptin()).isTrue()
    }

    val questionMandatory = SmartConsoPreferencesQuestion(
        questionId = 1,
        label = "mandtory question",
        description = null,
        answers = emptyList(),
        mandatory = true,
        answeredValue = "",
        responseTypeId = 1,
        style = SmartConsoPreferencesQuestionStyleType.RADIO,
        themeId = 1,
        temporaryAnsweredValue = null,
    )
    val questionNotMandatory = SmartConsoPreferencesQuestion(
        questionId = 1,
        label = "mandtory not question",
        description = null,
        answers = emptyList(),
        mandatory = false,
        answeredValue = "",
        responseTypeId = 1,
        style = SmartConsoPreferencesQuestionStyleType.RADIO,
        themeId = 1,
        temporaryAnsweredValue = null,
    )
    val smartConsoPreferencesAnsweredValue =
        SmartConsoPreferencesAnsweredValue(questionId = 1, answersChosen = listOf(1))

    @Test
    fun should_questionnaire_statuts_be_start_when_404_service() {
        given(questionnairePreferencesRepository.getQuestionnaire()).willAnswer {
            Single.just(
                SmartConsoPreferencesQuestionnaire(
                    questionnaireId = 1,
                    description = "Test",
                    label = "Test",
                    smartConsoPreferencesQuestions = emptyList(),
                    responseType = emptyList(),
                    themes = emptyList(),
                ),
            )
        }
        given(
            smartConsoPreferncesRepository.getSmartConsoPreferencesResponse(
                (any<String>()),
                any(),
            ),
        ).willAnswer {
            Single.error<SmartConsoPreferences>(
                ServiceNotFoundException(
                    null,
                    "empty",
                    Throwable("empty"),
                ),
            )
        }
        given(androidResources.getString(any<Int>(), any(), any())).willAnswer { "test" }
        viewModel.firstReload = true
        viewModel.onStartAnimationEnd()
        Truth.assertThat(viewModel.questionnaireState.get())
            .isEqualTo(QuestionnaireState.START_QUESTIONNAIRE)
    }

    @Test
    fun should_questionnaire_statuts_be_still_mandatory_when_still_mandatory_question_unanswered() {
        given(questionnairePreferencesRepository.getQuestionnaire()).willAnswer {
            Single.just(
                SmartConsoPreferencesQuestionnaire(
                    questionnaireId = 1,
                    description = "Test",
                    label = "Test",
                    smartConsoPreferencesQuestions = listOf(
                        questionMandatory.copy(questionId = 1),
                        questionMandatory.copy(2),
                        questionNotMandatory.copy(3),
                    ),
                    responseType = emptyList(),
                    themes = emptyList(),
                ),
            )
        }
        given(
            smartConsoPreferncesRepository.getSmartConsoPreferencesResponse(
                (any<String>()),
                any(),
            ),
        ).willAnswer {
            Single.just(
                SmartConsoPreferences(
                    questionnaireId = 1,
                    answers = listOf(smartConsoPreferencesAnsweredValue.copy(1)),
                ) to false,
            )
        }
        given(androidResources.getString(any<Int>(), any(), any())).willAnswer { "test" }
        viewModel.firstReload = true
        viewModel.onStartAnimationEnd()
        Truth.assertThat(viewModel.questionnaireState.get())
            .isEqualTo(QuestionnaireState.MANDATORY_STILL_UNANSWERED)
    }

    @Test
    fun should_questionnaire_statuts_be_continue_questionnaire_when_all_mandatory_question_unanswered_but_still_question_unanswered() {
        given(questionnairePreferencesRepository.getQuestionnaire()).willAnswer {
            Single.just(
                SmartConsoPreferencesQuestionnaire(
                    questionnaireId = 1,
                    description = "Test",
                    label = "Test",
                    smartConsoPreferencesQuestions = listOf(
                        questionMandatory.copy(questionId = 1),
                        questionMandatory.copy(2),
                        questionNotMandatory.copy(3),
                    ),
                    responseType = emptyList(),
                    themes = emptyList(),
                ),
            )
        }
        given(
            smartConsoPreferncesRepository.getSmartConsoPreferencesResponse(
                (any<String>()),
                any(),
            ),
        ).willAnswer {
            Single.just(
                SmartConsoPreferences(
                    questionnaireId = 1,
                    answers = listOf(
                        smartConsoPreferencesAnsweredValue.copy(1),
                        smartConsoPreferencesAnsweredValue.copy(2),
                    ),
                ) to false,
            )
        }
        given(androidResources.getString(any<Int>(), any(), any())).willAnswer { "test" }
        viewModel.firstReload = true
        viewModel.onStartAnimationEnd()
        Truth.assertThat(viewModel.questionnaireState.get())
            .isEqualTo(QuestionnaireState.CONTINUE_QUESTIONNAIRE)
    }

    @Test
    fun should_questionnaire_statuts_be_end_questionnaire_when_all__question_answered() {
        given(questionnairePreferencesRepository.getQuestionnaire()).willAnswer {
            Single.just(
                SmartConsoPreferencesQuestionnaire(
                    questionnaireId = 1,
                    description = "Test",
                    label = "Test",
                    smartConsoPreferencesQuestions = listOf(
                        questionMandatory.copy(questionId = 1),
                        questionMandatory.copy(2),
                        questionNotMandatory.copy(3),
                    ),
                    responseType = emptyList(),
                    themes = emptyList(),
                ),
            )
        }
        given(
            smartConsoPreferncesRepository.getSmartConsoPreferencesResponse(
                (any<String>()),
                any(),
            ),
        ).willAnswer {
            Single.just(
                SmartConsoPreferences(
                    questionnaireId = 1,
                    answers = listOf(
                        smartConsoPreferencesAnsweredValue.copy(1),
                        smartConsoPreferencesAnsweredValue.copy(2),
                        smartConsoPreferencesAnsweredValue.copy(3),
                    ),
                ) to false,
            )
        }
        given(androidResources.getString(any<Int>(), any(), any())).willAnswer { "test" }
        viewModel.firstReload = true
        viewModel.onStartAnimationEnd()
        Truth.assertThat(viewModel.questionnaireState.get())
            .isEqualTo(QuestionnaireState.END_QUESTIONNAIRE)
    }

    @Test
    fun should_optinStatus_be_false_when_otpin_ses_out() {
        given(userProfile.getAccount()).willAnswer {
            account.copy(
                optins = Account.Optins(
                    smartConso = false,
                    email = null,
                    shareDetails = null,
                    emailItm = null,
                    emailPartner = null,
                    groupement = null,
                    mail = null,
                    phone = null,
                    sms = null,
                    smsItm = null,
                    smsPartner = null,
                ),
            )
        }
        viewModel.updateStatus()
        viewModel.optinStatus.observeForever {
            Truth.assertThat(it).isFalse()
        }
    }

    @Test
    fun should_optinStatus_be_false_when_otpin_ses_null() {
        given(userProfile.getAccount()).willAnswer {
            account.copy(
                optins = Account.Optins(
                    smartConso = null,
                    email = null,
                    shareDetails = null,
                    emailItm = null,
                    emailPartner = null,
                    groupement = null,
                    mail = null,
                    phone = null,
                    sms = null,
                    smsItm = null,
                    smsPartner = null,
                ),
            )
        }
        viewModel.updateStatus()
        viewModel.optinStatus.observeForever {
            Truth.assertThat(it).isFalse()
        }
    }

    @Test
    fun should_optinStatus_be_false_when_otin_ses_true() {
        given(userProfile.getAccount()).willAnswer {
            account.copy(
                optins = Account.Optins(
                    smartConso = true,
                    email = null,
                    shareDetails = null,
                    emailItm = null,
                    emailPartner = null,
                    groupement = null,
                    mail = null,
                    phone = null,
                    sms = null,
                    smsItm = null,
                    smsPartner = null,
                ),
            )
        }
        viewModel.updateStatus()
        viewModel.optinStatus.observeForever {
            Truth.assertThat(it).isTrue()
        }
    }

    @Test
    fun sould_show_optin_when_first_run_and_optin_ses_true() {
        given(userProfile.getAccount()).willAnswer {
            account.copy(
                optins = Account.Optins(
                    smartConso = true,
                    email = null,
                    shareDetails = null,
                    emailItm = null,
                    emailPartner = null,
                    groupement = null,
                    mail = null,
                    phone = null,
                    sms = null,
                    smsItm = null,
                    smsPartner = null,
                ),
            )
        }
        given(onlinePreferences.isSmartConsoConsetShowed()).willAnswer { false }
        viewModel.updateStatus()
        Truth.assertThat(viewModel.optinSwitchVisible.get()).isTrue()
    }

    @Test
    fun should_redirect_to_optin_when_optin_is_optout() {
        given(userProfile.getAccount()).willAnswer {
            account.copy(
                optins = Account.Optins(
                    smartConso = Random.nextInt(
                        0,
                        2,
                    ).run { if (this == 0) return@run false else null },
                    email = null,
                    shareDetails = null,
                    emailItm = null,
                    emailPartner = null,
                    groupement = null,
                    mail = null,
                    phone = null,
                    sms = null,
                    smsItm = null,
                    smsPartner = null,
                ),
            )
        }
        viewModel.onUpdatePreferencesClicked(mock())
        viewModel.redirectionLiveData.observeForever {
            Truth.assertThat(it).isEqualTo(SmartConsoRedirection.OPTIN)
        }
    }

    @Test
    fun should_redirect_to_onborading_when_optin_is_optin_add_on_bording_never_showed() {
        given(userProfile.getAccount()).willAnswer {
            account.copy(
                optins = Account.Optins(
                    smartConso = true,
                    email = null,
                    shareDetails = null,
                    emailItm = null,
                    emailPartner = null,
                    groupement = null,
                    mail = null,
                    phone = null,
                    sms = null,
                    smsItm = null,
                    smsPartner = null,
                ),
            )
        }
        given(onlinePreferences.isSmartConsoQuestionnaireOnBoardingShowed()).willAnswer { false }
        viewModel.onUpdatePreferencesClicked(mock())
        viewModel.redirectionLiveData.observeForever {
            Truth.assertThat(it).isEqualTo(SmartConsoRedirection.ONBORDING)
        }
    }

    @Test
    fun should_redirect_to_questionnaire_when_optin_is_optin_add_on_bording_showed() {
        given(userProfile.getAccount()).willAnswer {
            account.copy(
                optins = Account.Optins(
                    smartConso = true,
                    email = null,
                    shareDetails = null,
                    emailItm = null,
                    emailPartner = null,
                    groupement = null,
                    mail = null,
                    phone = null,
                    sms = null,
                    smsItm = null,
                    smsPartner = null,
                ),
            )
        }
        given(onlinePreferences.isSmartConsoQuestionnaireOnBoardingShowed()).willAnswer { true }
        viewModel.onUpdatePreferencesClicked(mock())
        viewModel.redirectionLiveData.observeForever {
            Truth.assertThat(it).isEqualTo(SmartConsoRedirection.QUESTIONNAIRE)
        }
    }

    @Test
    fun should_redirect_to_cgu_when_url_is_equal_cgu() {
        viewModel.linkClickInterceptor.get()?.onLinkClick("tos")
        viewModel.redirectionLiveData.observeForever {
            Truth.assertThat(it).isEqualTo(SmartConsoRedirection.CGU)
        }
    }
}
