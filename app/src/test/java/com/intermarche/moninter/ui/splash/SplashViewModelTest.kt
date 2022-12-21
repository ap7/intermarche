package com.intermarche.moninter.ui.splash

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.onboarding.IsFreshVisitorUseCase
import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.system.AppVersionManager
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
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

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Before
    fun before() {
        viewModel = SplashViewModel(
            appVersionManager,
            mock(),
            mock(),
            mock(),
            mock(),
            isFreshVisitorUseCase = isFreshVisitorUseCase,
            backgroundDispatcher = testDispatcher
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
}
