package com.intermarche.moninter.ui.shared.views.product.filter

import android.content.SharedPreferences
import android.os.Build
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.product.FiltrableProductListUseCase
import com.intermarche.moninter.domain.product.ProductsFilters
import com.intermarche.moninter.domain.product.Sort
import com.intermarche.moninter.domain.utils.RequestState
import com.intermarche.moninter.domain.wording.WordingRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.tools.wording.WordingService
import com.intermarche.moninter.ui.shared.views.product.filter.FixturesFiltersModel.originFranceFilterViewModel
import com.intermarche.moninter.ui.shared.views.product.filter.FixturesFiltersModel.originFranceFilterViewModelFFOff
import com.intermarche.moninter.ui.shared.views.product.filter.ProductsFiltersFixtures.localProducerFilter
import com.intermarche.moninter.utils.CoroutinesTestRule
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class FiltersViewModelTest {
    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @ExperimentalCoroutinesApi
    val testDispatcher = UnconfinedTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Mock
    lateinit var filtrableProductListUseCase: FiltrableProductListUseCase

    @Mock
    lateinit var wordingRepository: WordingRepository

    private lateinit var viewModel: FiltersViewModel

    @Mock
    lateinit var mockPref: SharedPreferences

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        WordingService.init(wordingRepository)
        viewModel = FiltersViewModel(filtrableProductListUseCase, Mode.Category(), testDispatcher)
        given(filtrableProductListUseCase.currentSort).willReturn(Sort.DEFAULT)
        FeatureFlippingLocal.init(mockPref)
    }

    @Test
    fun should_action_init_reflect_changes() {
        // Given
        val filterStateObservable = BehaviorSubject.create<RequestState<ProductsFilters>>()
        given(filtrableProductListUseCase.filtersState).willReturn(filterStateObservable)

        val requestState1 = RequestState.Success(data = ProductsFiltersFixtures.productsFilter1)

        val loadingState = RequestState.Loading<ProductsFilters>()

        val requestState2 = RequestState.Success(data = ProductsFiltersFixtures.productsFilters2)

        // When
        viewModel.submitAction(FiltersViewModel.Action.Init)
        val state1 = viewModel.state.value

        filterStateObservable.onNext(requestState1)
        val state2 = viewModel.state.value

        filterStateObservable.onNext(loadingState)
        val state3 = viewModel.state.value

        filterStateObservable.onNext(requestState2)
        val state4 = viewModel.state.value

        // Then
        assertEquals(FiltersViewModel.State.Init, state1)

        assertEquals(
            FixturesFiltersModel.stateReady1.copy(
                filters = listOf(
                    FixturesFiltersModel.sortGroup,
                    FixturesFiltersModel.chipsGroup1.copy(expanded = false),
                    FixturesFiltersModel.chipsGroup2,
                ),
            ),
            state2,
        )

        assertEquals(
            FixturesFiltersModel.stateLoading.copy(
                filters = listOf(
                    FixturesFiltersModel.sortGroup,
                    FixturesFiltersModel.chipsGroup1.copy(expanded = false),
                    FixturesFiltersModel.chipsGroup2,
                ),
            ),
            state3,
        )

        assertEquals(
            FixturesFiltersModel.stateReady2.copy(
                filters = listOf(
                    FixturesFiltersModel.sortGroup,
                    FixturesFiltersModel.chipsGroup1.copy(expanded = false),
                ),
            ),
            state4,
        )
    }

    @Test
    fun should_action_clear_filter_reset_user_selections() {
        // Given
        given(filtrableProductListUseCase.filtersState).willReturn(
            Observable.just(
                RequestState.Success(ProductsFiltersFixtures.productsFilters2),
            ),
        )
        viewModel.submitAction(FiltersViewModel.Action.Init)

        given(filtrableProductListUseCase.resetFilterAndSort()).willReturn(Completable.complete())

        // When
        viewModel.submitAction(FiltersViewModel.Action.ClearFilters)

        // Then
        // Here means clearFilters stub were used.
    }

    @Test
    fun should_action_show_product_navigate() {
        // Given
        given(filtrableProductListUseCase.filtersState).willReturn(
            Observable.just(
                RequestState.Success(ProductsFiltersFixtures.productsFilters2),
            ),
        )
        viewModel.submitAction(FiltersViewModel.Action.Init)

        var eventsCount = 0
        viewModel.singleEvent.observeForever {
            eventsCount++
            when (eventsCount) {
                1 -> assertEquals(
                    FiltersViewModel.SingleEvent.TagSendFilterButtonPressed,
                    it.getValue(),
                )
                2 -> assertEquals(FiltersViewModel.SingleEvent.Close, it.getValue())
            }
        }

        viewModel.submitAction(FiltersViewModel.Action.ShowProducts)

        // Then
        assertEquals(2, eventsCount)
    }

    @Test
    fun should_action_back_navigate() {
        var eventsCount = 0
        viewModel.singleEvent.observeForever {
            eventsCount++
            when (eventsCount) {
                1 -> assertEquals(FiltersViewModel.SingleEvent.Close, it.getValue())
            }
        }

        viewModel.submitAction(FiltersViewModel.Action.Back)

        assertEquals(1, eventsCount)
    }

    @Test
    fun should_action_toggle_filter_refresh_data() {
        // Given
        given(filtrableProductListUseCase.filtersState).willReturn(
            Observable.just(
                RequestState.Success(ProductsFiltersFixtures.productsFilters2),
            ),
        )
        viewModel.submitAction(FiltersViewModel.Action.Init)

        given(filtrableProductListUseCase.toggleFilter(QueryFixtures.filter11)).willReturn(
            Completable.complete(),
        )
        viewModel.submitAction(
            FiltersViewModel.Action
                .ToggleFilter(FixturesFiltersModel.filterChips11),
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun should_action_expand_group_toggle_expanded() {
        runTest {
            // Given
            given(filtrableProductListUseCase.filtersState).willReturn(
                Observable.just(
                    RequestState.Success(
                        ProductsFiltersFixtures.productsFilter1,
                    ),
                ),
            )
            viewModel.submitAction(FiltersViewModel.Action.Init)
            given(filtrableProductListUseCase.filters)
                .willReturn(ProductsFiltersFixtures.productsFilter1.filters)

            // When
            val state1 = viewModel.state.value
            viewModel.submitAction(
                FiltersViewModel.Action.ExpandGroup(
                    state1!!.filters[1] as ChipsGroupModel,
                ),
            )

            val state2 = viewModel.state.value
            val chipsGroups = state1.filters as List<ChipsGroupModel>
            val chipsGroups2 = state2!!.filters as List<ChipsGroupModel>
            // Then
            assertFalse(chipsGroups[0].expanded)
            assertFalse(chipsGroups[1].expanded)
            assertFalse(chipsGroups[2].expanded)

            assertFalse(chipsGroups2[0].expanded)
            assertTrue(chipsGroups2[1].expanded)
            assertFalse(chipsGroups2[2].expanded)
        }
    }

    @Test
    fun should_action_retry_refresh_data() {
        // Given
        given(filtrableProductListUseCase.filtersState).willReturn(
            Observable.just(
                RequestState.Error(Exception()),
            ),
        )
        viewModel.submitAction(FiltersViewModel.Action.Init)

        given(filtrableProductListUseCase.retry()).willReturn(Completable.complete())
        viewModel.submitAction(FiltersViewModel.Action.Retry)
    }

    @Test
    fun should_have_origin_France_filter_FF_on() {
        val filterStateObservable = BehaviorSubject.create<RequestState<ProductsFilters>>()
        given(filtrableProductListUseCase.filtersState).willReturn(filterStateObservable)
        given(
            mockPref.getBoolean(
                FeatureFlippingConfig.getOriginFranceId(),
                false,
            ),
        ).willReturn(true)

        val requestState1 =
            RequestState.Success(data = ProductsFiltersFixtures.productsFilterWithOriginFrance)
        viewModel.submitAction(FiltersViewModel.Action.Init)
        filterStateObservable.onNext(requestState1)
        val state = viewModel.state.value
        Truth.assertThat(state!!.filters[3]).isEqualTo(originFranceFilterViewModel)
    }

    @Test
    fun should_have_origin_France_filter_FF_off() {
        val filterStateObservable = BehaviorSubject.create<RequestState<ProductsFilters>>()
        given(filtrableProductListUseCase.filtersState).willReturn(filterStateObservable)
        given(
            mockPref.getBoolean(
                FeatureFlippingConfig.getOriginFranceId(),
                false,
            ),
        ).willReturn(false)
        val requestState1 =
            RequestState.Success(data = ProductsFiltersFixtures.productsFilterWithOriginFrance)
        viewModel.submitAction(FiltersViewModel.Action.Init)
        filterStateObservable.onNext(requestState1)
        val state = viewModel.state.value
        Truth.assertThat(state!!.filters.contains(originFranceFilterViewModel))
            .isFalse()
        Truth.assertThat(
            (state.filters as List<ChipsGroupModel>)
                .flatMap { it.filters }.contains(originFranceFilterViewModelFFOff),
        )
            .isTrue()
    }

    @Test
    fun should_have_local_producer_filter() {
        val filterStateObservable = BehaviorSubject.create<RequestState<ProductsFilters>>()
        given(filtrableProductListUseCase.filtersState).willReturn(filterStateObservable)
        given(
            mockPref.getBoolean(
                FeatureFlippingConfig.getOriginFranceId(),
                false,
            ),
        ).willReturn(true)

        val requestState1 =
            RequestState.Success(data = ProductsFiltersFixtures.localProducerFilterFixture)
        viewModel.submitAction(FiltersViewModel.Action.Init)
        filterStateObservable.onNext(requestState1)
        val state = viewModel.state.value
        Truth.assertThat(state!!.filters[3]).isInstanceOf(FilterSwitchViewModel::class.java)
        Truth.assertThat((state.filters[3] as FilterSwitchViewModel).filter)
            .isEqualTo(localProducerFilter)
    }
}
