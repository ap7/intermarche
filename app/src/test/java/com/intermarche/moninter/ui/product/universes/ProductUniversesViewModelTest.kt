package com.intermarche.moninter.ui.product.universes

import android.os.Build
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import app.cash.turbine.test
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.dynamicui.DYNAMIC_UI_TYPE
import com.intermarche.moninter.domain.dynamicui.GetDynamicUiUseCase
import com.intermarche.moninter.domain.product.category.GetUniversesUseCase
import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult
import com.intermarche.moninter.domain.product.category.GetUniversesUseCaseResult.NoEcommerceStoreResult
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.product.Data as productData
import com.intermarche.moninter.ui.store.Data as storeData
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
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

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

    @Rule
    @JvmField
    var instantTaskExecutorRule: InstantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        productData = productData()
        storeData = storeData()
        useCase = mock()
        dynamicUiUseCase = mock()
        storesManager = mock()
        given(storesManager.getStoreOrError(any())).willReturn(Single.just(store))
        given(
            dynamicUiUseCase.getCategoryDynamicUi(
                "2",
                DYNAMIC_UI_TYPE.RAYON
            )
        ).willReturn(Single.just(empty()))
        viewModel = ProductUniversesViewModel(useCase, dynamicUiUseCase)
    }

    @Test
    fun should_observe_universes() {
        runTest {
            val observable: Observable<GetUniversesUseCaseResult> =
                Observable.just(
                    GetUniversesUseCaseResult.SuccessResult(
                        null,
                        listOf(category),
                        false
                    )
                )
            given(useCase.execute(eq(false))).willReturn(observable)
            viewModel.observeCategories()
            // Then
            viewModel.state.test {
                val result = awaitItem()
                Truth.assertThat(result.universesItemMap).isNotEmpty()
                Truth.assertThat(result.isLoading).isFalse()
            }
        }
        // Given
    }

    @Test
    fun should_remove_empty_view() {
        runTest {
            // Given
            val single: Observable<GetUniversesUseCaseResult> =
                Observable.just(
                    GetUniversesUseCaseResult.SuccessResult(
                        null,
                        listOf(category),
                        false
                    )
                )
            given(useCase.execute(eq(false))).willReturn(single)
            viewModel.observeCategories()

            // Then
            viewModel.state.test {
                val result = awaitItem()
                Truth.assertThat(result.universesItemMap).isNotNull()
                Truth.assertThat(result.isLoading).isFalse()
            }
        }
    }

    @Test
    fun should_split_universe() {
        runTest {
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
                        false
                    )
                )
            given(useCase.execute(eq(false))).willReturn(observable)
            viewModel.observeCategories()
            // Then
            viewModel.state.test {
                val result = awaitItem()
                if (result is UniversesListViewState.ListState) {
                    Truth.assertThat(
                        result.universesItemMap?.get(UniversesItemType.Unmissable)?.map { it.name }
                    ).isEqualTo(
                        listOf("test1", "test2", "test3", "test4")
                    )
                    Truth.assertThat(
                        result.universesItemMap?.get(UniversesItemType.Universes)?.map { it.name }
                    ).isEqualTo(
                        listOf("test5", "test6", "test7")
                    )
                    Truth.assertThat(result.isLoading).isFalse()
                }
            }
        }
    }

    @Test
    fun should_split_universe_less_of_4() {
        runTest {
            val observable: Observable<GetUniversesUseCaseResult> =
                Observable.just(
                    GetUniversesUseCaseResult.SuccessResult(
                        null,
                        listOf(
                            category.copy(1, "test1"),
                            category.copy(2, "test2"),
                            category.copy(3, "test3")
                        ),
                        false
                    )
                )
            given(useCase.execute(eq(false))).willReturn(observable)
            viewModel.observeCategories()
            // Then
            viewModel.state.test {
                val result = awaitItem()
                if (result is UniversesListViewState.ListState) {
                    Truth.assertThat(
                        result.universesItemMap?.get(UniversesItemType.Unmissable)?.map { it.name }
                    ).isEqualTo(
                        listOf("test1", "test2", "test3")
                    )
                    Truth.assertThat(
                        result.universesItemMap?.get(UniversesItemType.Universes)?.map { it.name }
                    ).isNull()
                    Truth.assertThat(result.isLoading).isFalse()
                }
            }
        }
    }

    @Test
    fun should_observe_state_NO_ecommerce_when_store_is_not_ecommerce() {
        runTest {
            // Given
            given(useCase.execute(eq(false))).willReturn(
                Observable.just(
                    NoEcommerceStoreResult
                )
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
