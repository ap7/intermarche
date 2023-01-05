package com.intermarche.moninter.ui.splash

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.onboarding.IsFreshVisitorUseCase
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.featureflipping.FeatureFlippingRepository
import com.intermarche.moninter.i_annotation.Feature
import com.intermarche.moninter.system.AppVersionManager
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class SplashViewModelTest {

    lateinit var viewModel: SplashViewModel

    @Mock
    lateinit var appVersionManager: AppVersionManager

    @Mock
    lateinit var isFreshVisitorUseCase: IsFreshVisitorUseCase

    private val testDispatcher = StandardTestDispatcher()

    @Mock
    lateinit var featureFlippingRepository: FeatureFlippingRepository

    @Mock
    lateinit var remoteConfigContract: RemoteConfigContract

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Mock
    lateinit var mockPref: SharedPreferences

    @Before
    fun before() {
        FeatureFlippingLocal.init(mockPref)
        viewModel = SplashViewModel(
            appVersionManager,
            mock(),
            mock(),
            isFreshVisitorUseCase = isFreshVisitorUseCase,
            featureFlippingRepository = featureFlippingRepository,
            backgroundDispatcher = testDispatcher,
            remoteConfigContract = remoteConfigContract,
            appVersionStatusManager = mock()
        )
    }

    @Test
    fun should_observe() {
        runTest {
            // Given
            val mock = mock<AppVersionInfos>()
            given(appVersionManager.observeAppVersionInfo()).willReturn(
                Result.success(
                    mock
                )
            )

            // Then
            val result = viewModel.observeAppVersionInfo()
            Truth.assertThat(result.getOrNull()).isEqualTo(mock)
        }
    }

    @Test
    fun should_update_ff_after_update_remote_config() {
        runTest {
            given(remoteConfigContract.fetchRemoteConfigDataBlocking()).willReturn(
                Result.success(
                    true
                )
            )
            given(featureFlippingRepository.fetchAppFeatures()).willReturn(
                Observable.just(
                    listOf(
                        Feature("id_test", name = "test", isEnabled = true)
                    )
                )
            )
            viewModel.doSplashScreen()
            // List of Feature contain also default values
            Truth.assertThat(FeatureFlippingLocal.appFeatures).contains(
                Feature("id_test", name = "test", isEnabled = true)

            )
        }
    }
}
