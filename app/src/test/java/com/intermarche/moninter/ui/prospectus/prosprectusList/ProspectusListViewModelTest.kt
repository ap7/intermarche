package com.intermarche.moninter.ui.prospectus.prosprectusList

import android.content.SharedPreferences
import android.os.Build
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.testing.TestLifecycleOwner
import app.cash.turbine.test
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.store.prospectus.ProspectusProviderUseCase
import com.intermarche.moninter.domain.store.prospectus.ProspectusSummary
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.home.UiHomeProspectus
import com.intermarche.moninter.utils.BuildConfig
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ProspectusListViewModelTest {
    @Mock
    lateinit var useCase: ProspectusProviderUseCase

    @Mock
    lateinit var userStoresManager: UserStoresManager

    @OptIn(ExperimentalCoroutinesApi::class)
    val testDispatcher = StandardTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)
    lateinit var viewModel: ProspectusListViewModel

    val testLifecycleOwner = TestLifecycleOwner(Lifecycle.State.STARTED)
    private val store = com.intermarche.moninter.ui.store.Data().domain.store

    @Rule
    @JvmField
    var instantTaskExecutorRule: InstantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var mockFFPref: SharedPreferences

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before()
    fun setup() {
        TimeZone.setDefault(TimeZone.getTimeZone("GMT+1"))
        MockitoAnnotations.openMocks(this)
        given(userStoresManager.getStoreOrError()).willReturn(Single.just(store))
        viewModel = ProspectusListViewModel(useCase, testDispatcher)
        testLifecycleOwner.lifecycle.addObserver(viewModel)
        FeatureFlippingLocal.init(mockFFPref)
    }

    val prospectus = ProspectusSummary(
        name = "Les 4 semaines les moins chères de France",
        thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/uploads/catalog/3255/images/3/0.jpg",
        validityStartDate = ZonedDateTime.of(2023, 1, 16, 0, 0, 6, 0, ZoneId.of("+01:00")),
        validityEndDate = ZonedDateTime.of(2023, 1, 21, 23, 55, 6, 0, ZoneId.of("+01:00")),
        catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118GRJanvier2?v=v01",
        catalogId = 3605,
        campaignDesignation = "050727062023-PfTm5nRF",
    )
    val uiHomeProspectus = UiHomeProspectus(
        prospectusSummary = prospectus,
        name = "Les 4 semaines les moins chères de France",
        thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/uploads/catalog/3255/images/3/0.jpg",
        validity = if (BuildConfig.FLAVOR == "fr") "Du 16/01 au 21/01" else "De 16/01 a 21/01",
        catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118GRJanvier2?v=v01",
        catalogId = 3605,
    )

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun should_trigger_call_re_fetch_with_force_load_false_on_resume() {
        runTest(testDispatcher) {
            given(useCase.getProspectusSummaryList(any(), any())).willReturn(
                Result.success(
                    listOf(
                        prospectus,
                    ),
                ),
            )
            // Then
            testLifecycleOwner.currentState = Lifecycle.State.RESUMED
            advanceUntilIdle()
            viewModel.state.filter { !it.loading }.test {
                Truth.assertThat(this.awaitItem()).isEqualTo(
                    State.Success<ProspectusGridUiState>(
                        ProspectusGridUiState(
                            uiHomeProspectusList = listOf(
                                uiHomeProspectus.copy(prospectus),
                            ),
                        ),
                    ),
                )
                cancelAndIgnoreRemainingEvents()
            }
        }
    }

    @Test
    fun should_trigger_call_re_fetch_with_force_load_true_when_reload_called() {
        runTest {
            given(useCase.getProspectusSummaryList(eq(true), any())).willReturn(

                Result.success(
                    listOf(
                        prospectus,
                    ),
                ),

            )
            // Then
            viewModel.reloadProspectus()
            advanceUntilIdle()
            viewModel.state.filter { !it.loading }.test {
                Truth.assertThat(this.awaitItem()).isEqualTo(
                    State.Success<ProspectusGridUiState>(
                        ProspectusGridUiState(
                            uiHomeProspectusList = listOf(
                                uiHomeProspectus.copy(prospectus),
                            ),
                        ),
                    ),
                )
                cancelAndIgnoreRemainingEvents()
            }
        }
    }

    @Test
    fun should_get_state_error_when_use_case_fail() {
        runTest {
            given(useCase.getProspectusSummaryList(any(), any())).willReturn(
                Result.failure(
                    Throwable("Test faill"),
                ),
            )
            // Then
            viewModel.reloadProspectus()
            advanceUntilIdle()
            viewModel.state.filter { !it.loading }.test {
                Truth.assertThat(this.awaitItem().error).isTrue()
                cancelAndIgnoreRemainingEvents()
            }
        }
    }
}
