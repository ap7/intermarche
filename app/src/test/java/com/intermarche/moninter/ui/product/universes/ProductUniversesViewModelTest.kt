package com.intermarche.moninter.ui.product.universes

import android.content.SharedPreferences
import android.os.Build
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import app.cash.turbine.test
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.dynamicui.DynamicUiType
import com.intermarche.moninter.domain.dynamicui.GetDynamicUiUseCase
import com.intermarche.moninter.domain.product.category.GetUniversesUseCase
import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult
import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult.NoEcommerceStoreResult
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.store.shop.store
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import com.intermarche.moninter.ui.product.Data as productData
import com.intermarche.moninter.ui.store.Data as storeData

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ProductUniversesViewModelTest {

    private lateinit var useCase: GetUniversesUseCase
    private lateinit var viewModel: ProductUniversesViewModel
    private lateinit var productData: productData
    private lateinit var storeData: storeData
    private lateinit var dynamicUiUseCase: GetDynamicUiUseCase
    private lateinit var storesManager: UserStoresManager

    val dispatcher = UnconfinedTestDispatcher()

    @Rule
    @JvmField
    var instantTaskExecutorRule: InstantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(dispatcher)

    @Mock
    lateinit var mockPref: SharedPreferences

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        FeatureFlippingLocal.init(mockPref)
        productData = productData()
        storeData = storeData()
        useCase = mock()
        dynamicUiUseCase = mock()
        storesManager = mock()
        given(storesManager.getStoreOrError(any())).willReturn(Single.just(store))
        given(
            dynamicUiUseCase.getCategoryDynamicUi(
                "2",
                DynamicUiType.RAYON,
            ),
        ).willReturn(Single.just(empty()))
        viewModel = ProductUniversesViewModel(useCase, dynamicUiUseCase)
    }

    @Test
    fun should_observe_universes() {
        runTest {
            given(
                mockPref.getBoolean(
                    eq(FeatureFlippingConfig.getSplitedUniversId()),
                    any(),
                ),
            ).willReturn(true)
            val observable: Observable<GetUniversesUseCaseResult> =
                Observable.just(
                    GetUniversesUseCaseResult.SuccessResult(
                        null,
                        listOf(category),
                        false,
                    ),
                )
            given(useCase.execute(eq(false))).willReturn(observable)
            viewModel.observeCategories()
            // Then
            viewModel.state.test {
                val result = awaitItem()
                Truth.assertThat((result as UniversesListViewState.SplitListState).map).isNotEmpty()
                Truth.assertThat(result.isLoading).isFalse()
            }
        }
        // Given
    }

    @Test
    fun should_remove_empty_view_split_univers_on() {
        runTest {
            // Given
            given(
                mockPref.getBoolean(
                    eq(FeatureFlippingConfig.getSplitedUniversId()),
                    any(),
                ),
            ).willReturn(true)
            val single: Observable<GetUniversesUseCaseResult> =
                Observable.just(
                    GetUniversesUseCaseResult.SuccessResult(
                        null,
                        listOf(category),
                        false,
                    ),
                )
            given(useCase.execute(eq(false))).willReturn(single)
            viewModel.observeCategories()

            // Then
            viewModel.state.test {
                val result = awaitItem()
                Truth.assertThat((result as UniversesListViewState.SplitListState).map).isNotEmpty()
                Truth.assertThat(result.isLoading).isFalse()
            }
        }
    }

    @Test
    fun should_remove_empty_view_split_univers_off() {
        runTest {
            // Given
            given(
                mockPref.getBoolean(
                    eq(FeatureFlippingConfig.getSplitedUniversId()),
                    any(),
                ),
            ).willReturn(false)
            val single: Observable<GetUniversesUseCaseResult> =
                Observable.just(
                    GetUniversesUseCaseResult.SuccessResult(
                        null,
                        listOf(category),
                        false,
                    ),
                )
            given(useCase.execute(eq(false))).willReturn(single)
            viewModel.observeCategories()

            // Then
            viewModel.state.test {
                val result = awaitItem()
                Truth.assertThat(result).isInstanceOf(UniversesListViewState.ListState::class.java)
                Truth.assertThat((result as UniversesListViewState.ListState).list).isNotEmpty()
                Truth.assertThat(result.isLoading).isFalse()
            }
        }
    }

    @Test
    fun should_split_universe() {
        runTest {
            given(
                dynamicUiUseCase.getCategoryDynamicUi(
                    any(),
                    any(),
                ),
            ).willReturn(Single.just(empty()))
            given(
                mockPref.getBoolean(
                    eq(FeatureFlippingConfig.getSplitedUniversId()),
                    any(),
                ),
            ).willReturn(true)
            val observable: Observable<GetUniversesUseCaseResult> =
                Observable.just(
                    GetUniversesUseCaseResult.SuccessResult(
                        null,
                        listOf(
                            category.copy(1, "test1"),
                            category.copy(2, "test2"),
                            category.copy(3, "test3"),
                            category.copy(4, "test4"),
                            category.copy(5, "test5"),
                            category.copy(6, "test6"),
                            category.copy(7, "test7"),
                        ),
                        false,
                    ),
                )
            given(useCase.execute(eq(false))).willReturn(observable)
            viewModel.observeCategories()
            // Then
            viewModel.state.filterNot { it is UniversesListViewState.Init }.test {
                val result = awaitItem() as UniversesListViewState.SplitListState
                Truth.assertThat(
                    result.map.get(UniversesItemType.Unmissable)?.map { it.name },
                ).isEqualTo(
                    listOf("test1", "test2", "test3", "test4"),
                )
                Truth.assertThat(
                    result.map.get(UniversesItemType.Universes)?.map { it.name },
                ).isEqualTo(
                    listOf("test5", "test6", "test7"),
                )
                Truth.assertThat(result.isLoading).isFalse()
            }
        }
    }

    @Test
    fun should_not_split_universes_ff_off() {
        runTest {
            given(
                dynamicUiUseCase.getCategoryDynamicUi(
                    any(),
                    any(),
                ),
            ).willReturn(Single.just(empty()))
            given(
                mockPref.getBoolean(
                    eq(FeatureFlippingConfig.getSplitedUniversId()),
                    any(),
                ),
            ).willReturn(false)
            val observable: Observable<GetUniversesUseCaseResult> =
                Observable.just(
                    GetUniversesUseCaseResult.SuccessResult(
                        null,
                        listOf(
                            category.copy(1, "test1"),
                            category.copy(2, "test2"),
                            category.copy(3, "test3"),
                            category.copy(4, "test4"),
                            category.copy(5, "test5"),
                            category.copy(6, "test6"),
                            category.copy(7, "test7"),
                        ),
                        false,
                    ),
                )
            given(useCase.execute(eq(false))).willReturn(observable)
            viewModel.observeCategories()
            // Then
            viewModel.state.test {
                val result = awaitItem()

                if (result is UniversesListViewState.ListState) {
                    Truth.assertThat(
                        result.list.map { it.name },
                    ).isEqualTo(
                        listOf("test1", "test2", "test3", "test4", "test5", "test6", "test7"),
                    )
                    Truth.assertThat(result.list).isNotEmpty()
                    Truth.assertThat(result.isLoading).isFalse()
                }
            }
        }
    }

    @Test
    fun should_split_universe_less_of_4() {
        runTest {
            given(
                dynamicUiUseCase.getCategoryDynamicUi(
                    any(),
                    any(),
                ),
            ).willReturn(Single.just(empty()))

            given(
                mockPref.getBoolean(
                    eq(FeatureFlippingConfig.getSplitedUniversId()),
                    any(),
                ),
            ).willReturn(true)
            val observable: Observable<GetUniversesUseCaseResult> =
                Observable.just(
                    GetUniversesUseCaseResult.SuccessResult(
                        null,
                        listOf(
                            category.copy(1, "test1"),
                            category.copy(2, "test2"),
                            category.copy(3, "test3"),
                        ),
                        false,
                    ),
                )
            given(useCase.execute(eq(false))).willReturn(observable)
            viewModel.observeCategories()
            // Then
            viewModel.state.filterNot { it is UniversesListViewState.Init }.test {
                val result = awaitItem() as UniversesListViewState.SplitListState
                Truth.assertThat(
                    result.map.get(UniversesItemType.Unmissable)?.map { it.name },
                ).isEqualTo(
                    listOf("test1", "test2", "test3"),
                )
                Truth.assertThat(
                    result.map.get(UniversesItemType.Universes)?.map { it.name },
                ).isEmpty()
                Truth.assertThat(result.isLoading).isFalse()
            }
        }
    }

    @Test
    fun should_observe_state_NO_ecommerce_when_store_is_not_ecommerce() {
        runTest {
            // Given
            given(useCase.execute(eq(false))).willReturn(
                Observable.just(
                    NoEcommerceStoreResult,
                ),
            )
            // When
            viewModel.observeCategories()

            viewModel.state.test {
                val result = awaitItem()
                Truth.assertThat(result).isEqualTo(UniversesListViewState.NoEcommerce)
            }
        }
    }
}

private val category = ProductCategory(2, "name", "url", 2, false)
