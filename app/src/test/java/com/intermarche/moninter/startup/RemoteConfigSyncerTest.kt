package com.intermarche.moninter.startup

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.GetRemoteOrderStatusConfigUseCase
import com.intermarche.moninter.domain.wording.WordingRepository
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.featureflipping.FeatureFlippingRepository
import com.intermarche.moninter.iannotation.Feature
import com.intermarche.moninter.tools.ABTest
import com.intermarche.moninter.tools.wording.WordingService
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.given
import io.reactivex.Observable
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify

@RunWith(MockitoJUnitRunner::class)
class RemoteConfigSyncerTest {
    @Mock
    lateinit var featureFlippingRepository: FeatureFlippingRepository

    @Mock
    lateinit var getRemoteOrderStatusConfigUseCase: GetRemoteOrderStatusConfigUseCase

    @Mock
    lateinit var abTest: ABTest

    @Mock
    lateinit var wordingRepository: WordingRepository

    @OptIn(ExperimentalCoroutinesApi::class)
    private val testDispatcher = UnconfinedTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Before
    fun setup() {
        WordingService.init(wordingRepository)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `doSync calls the expected functions`() = runTest(testDispatcher) {
        val remoteConfigSyncer = RemoteConfigSyncer(
            featureFlippingRepository,
            getRemoteOrderStatusConfigUseCase,
        )

        given(featureFlippingRepository.fetchAppFeatures()).willReturn(
            Observable.just(
                listOf(
                    Feature("id_test", name = "test", isEnabled = true),
                ),
            ),
        )

        // Call the function under test
        remoteConfigSyncer.doSync(backgroundDispatcher = testDispatcher)

        // Verify that the expected functions were called
        verify(wordingRepository).syncWording()
        verify(getRemoteOrderStatusConfigUseCase).execute()
        verify(featureFlippingRepository).fetchAppFeatures()
        Truth.assertThat(FeatureFlippingLocal.appFeatures)
            .contains(Feature("id_test", name = "test", isEnabled = true))
    }
}
