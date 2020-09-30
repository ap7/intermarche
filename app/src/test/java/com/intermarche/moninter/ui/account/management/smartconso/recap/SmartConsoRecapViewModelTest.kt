package com.intermarche.moninter.ui.account.management.smartconso.recap

import android.content.SharedPreferences
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesQuestionnaireRepository
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesRepository
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.account.Data
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection
import com.intermarche.moninter.utils.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import kotlin.random.Random


@RunWith(MockitoJUnitRunner.Silent::class)
class SmartConsoRecapViewModelTest {
    @Mock
    lateinit var onlinePreferences: OnlinePreferences

    @Mock
    lateinit var accountService: AccountService

    @Mock
    lateinit var userProfile: UserProfile

    @Mock
    lateinit var smartConsoPreferencesRepository: SmartConsoPreferencesRepository

    @Mock
    lateinit var questionnairePreferencesRepository: SmartConsoPreferencesQuestionnaireRepository

    @Mock
    lateinit var androidResources: AndroidResources
    lateinit var viewModel: SmartConsoRecapViewModel

    @Mock
    lateinit var mockPreferences: SharedPreferences


    @Before
    fun setup() {
        LocalFeatureFlipping.init(mockPreferences)
        LocalFeatureFlipping.isTesting = true
        given(androidResources.getString(any())).willReturn("test")
        viewModel = SmartConsoRecapViewModel(onlinePreferences = onlinePreferences, accountService = accountService, userProfile = userProfile, smartConsoPreferencesRepository = smartConsoPreferencesRepository, questionnairePreferencesRepository = questionnairePreferencesRepository, androidResources = androidResources)
    }

    @Rule
    @JvmField
    var instantTaskExecutorRule: InstantTaskExecutorRule = InstantTaskExecutorRule()

    @Test
    fun should_redirect_to_optin_when_option_screen_not_showed() {
        val optins = Data.onlineAccount.optins?.copy(smartConso = Random.nextBoolean())
        val account = Data.onlineAccount.copy(optins = optins)
        given(onlinePreferences.isSmartConsoConsetShowed()).willReturn(false)
        given(userProfile.getAccount()).willReturn(account)
        viewModel.redirectionLiveData.observeForever {
            Truth.assertThat(it).isInstanceOf(SmartConsoRedirection.OPTIN::class.java)
        }

        viewModel.onUpdatePreferencesClicked()


    }

    @Test
    fun should_redirect_to_optin_when_option_is_off() {
        val optins = Data.onlineAccount.optins?.copy(smartConso = false)
        val account = Data.onlineAccount.copy(optins = optins)
        given(onlinePreferences.isSmartConsoConsetShowed()).willReturn(true)
        given(onlinePreferences.isSmartConsoQuestionnaireOnBoardingShowed()).willReturn(false)
        given(userProfile.getAccount()).willReturn(account)
        viewModel.redirectionLiveData.observeForever {
            Truth.assertThat(it).isInstanceOf(SmartConsoRedirection.OPTIN::class.java)
        }
        viewModel.onUpdatePreferencesClicked()
    }


    @Test
    fun should_redirect_to_tuto_when_tuto_not_showed() {
        val optins = Data.onlineAccount.optins?.copy(smartConso = true)
        val account = Data.onlineAccount.copy(optins = optins)
        given(onlinePreferences.isSmartConsoConsetShowed()).willReturn(true)
        given(onlinePreferences.isSmartConsoQuestionnaireOnBoardingShowed()).willReturn(false)
        given(userProfile.getAccount()).willReturn(account)
        viewModel.redirectionLiveData.observeForever {
            Truth.assertThat(it).isInstanceOf(SmartConsoRedirection.ONBORDING::class.java)
        }
        viewModel.onUpdatePreferencesClicked()
    }

    @Test
    fun should_redirect_to_questionaire_when_optin_true_showed_on_bording_showed() {
        val optins = Data.onlineAccount.optins?.copy(smartConso = true)
        val account = Data.onlineAccount.copy(optins = optins)
        given(onlinePreferences.isSmartConsoConsetShowed()).willReturn(true)
        given(onlinePreferences.isSmartConsoQuestionnaireOnBoardingShowed()).willReturn(true)
        given(userProfile.getAccount()).willReturn(account)
        viewModel.redirectionLiveData.observeForever {
            Truth.assertThat(it).isInstanceOf(SmartConsoRedirection.QUESTIONNAIRE::class.java)
        }
        viewModel.onUpdatePreferencesClicked()
    }
}
