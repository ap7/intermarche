package com.intermarche.moninter.ui.splash

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.onboarding.IsFreshVisitorUseCase
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.featureflipping.FeatureFlippingRepository
import com.intermarche.moninter.iannotation.Feature
import com.intermarche.moninter.startup.RemoteConfigSyncer
import com.intermarche.moninter.system.AppVersionManager
import com.intermarche.moninter.tools.wording.WordingService
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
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

    @Mock
    lateinit var featureFlippingRepository: FeatureFlippingRepository

    private val testDispatcher = StandardTestDispatcher()

    private val remoteConfigContract: RemoteConfigContract = object : RemoteConfigContract {
        override val onFetchFinished: SharedFlow<Result<Boolean>> = MutableSharedFlow()

        override suspend fun fetchRemoteConfigDataBlocking() {
            // Nothing to do
        }

        override fun getRemoteConfigString(remoteKey: String): Observable<String> {
            return Observable.just("test")
        }

        override suspend fun getRemoteConfigStringSuspend(remoteKey: String): Result<String> {
            return Result.success("test")
        }

        override suspend fun getRemoteConfigBoolean(remoteKey: String): Boolean {
            return true
        }
    }

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Mock
    lateinit var mockPref: SharedPreferences

    @Before
    fun before() {
        FeatureFlippingLocal.init(mockPref)
        WordingService.init(mock())
        viewModel = SplashViewModel(
            appVersionManager,
            mock(),
            mock(),
            isFreshVisitorUseCase = isFreshVisitorUseCase,
            remoteConfigSyncer = RemoteConfigSyncer(
                featureFlippingRepository, mock(),
            ),
            backgroundDispatcher = testDispatcher,
            remoteConfigContract = remoteConfigContract,
            appVersionStatusManager = mock(),
        )
    }

    @Test
    fun should_observe() {
        runTest {
            // Given
            val mock = mock<AppVersionInfos>()
            given(appVersionManager.observeAppVersionInfo()).willReturn(
                Result.success(
                    mock,
                ),
            )

            // Then
            val result = viewModel.observeAppVersionInfo()
            Truth.assertThat(result.getOrNull()).isEqualTo(mock)
        }
    }

    @Test
    fun should_update_ff_after_update_remote_config() {
        runTest {
            given(featureFlippingRepository.fetchAppFeatures()).willReturn(
                Observable.just(
                    listOf(
                        Feature("id_test", name = "test", isEnabled = true),
                    ),
                ),
            )

            viewModel.doSplashScreen()
            // List of Feature contain also default values
            Truth.assertThat(FeatureFlippingLocal.appFeatures).contains(
                Feature("id_test", name = "test", isEnabled = true),

            )
        }
    }
}
