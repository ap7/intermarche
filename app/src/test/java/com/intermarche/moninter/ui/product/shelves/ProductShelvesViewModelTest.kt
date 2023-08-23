package com.intermarche.moninter.ui.product.shelves

import android.os.Build
import app.cash.turbine.test
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.category.brandTileFixture
import com.intermarche.moninter.domain.product.category.listTileFixture
import com.intermarche.moninter.domain.product.category.navigationTileFixture
import com.intermarche.moninter.ui.State.Loading
import com.intermarche.moninter.ui.State.Success
import com.intermarche.moninter.ui.product.shelves.view.ShelvesUiData
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.then
import io.reactivex.subjects.BehaviorSubject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale
import com.intermarche.moninter.ui.product.Data as productData
import com.intermarche.moninter.ui.store.Data as storeData

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ProductShelvesViewModelTest {

    private lateinit var locale: Locale
    private lateinit var repository: ProductCategoryRepository
    private lateinit var viewModel: ProductShelvesViewModel
    private lateinit var localPreferences: LocalPreferences
    private lateinit var productData: productData
    private lateinit var storeData: storeData
    private val testDispatcher = StandardTestDispatcher()

    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)
    private val category2 by lazy {
        ProductCategory(
            id = 2,
            name = "name",
            imageUrl = "url",
            productCount = 2,
            hasSubCategories = false,
        )
    }

    private val category1 by lazy {
        ProductCategory(
            id = 1,
            name = "name",
            imageUrl = "url",
            productCount = 0,
            hasSubCategories = false,
        )
    }

    @Before
    fun before() {
        productData = productData()
        storeData = storeData()
        repository = mock()
        locale = Locale.FRANCE
        localPreferences = mock()
    }

    @Test
    fun should_observe_shelves() = runTest(testDispatcher) {
        // Given
        viewModel = ProductShelvesViewModel(
            repository = repository,
            parentCategory = category1,
            backgroundDispatcher = testDispatcher,
        )
        val observable = BehaviorSubject.create<List<ProductCategory>>()
        given(repository.observeCategories(any())).willReturn(observable)
        val expectedData = ShelvesUiData(
            categories = listOf(category2),
            navigationTiles = emptyList(),
            showShelfAlcohol = false,
        )
        // WHEN
        launch(testDispatcher) {
            observable.onNext(listOf(category2))
        }
        // Then
        viewModel.state.test {
            Truth.assertThat(awaitItem()).isInstanceOf(Loading::class.java)
            advanceUntilIdle()
            // Then
            val nextItem = awaitItem()
            Truth.assertThat(nextItem).isInstanceOf(Success::class.java)
            val result: ShelvesUiData = (nextItem as Success).data
            Truth.assertThat(expectedData).isEqualTo(result)
        }
        then(repository).should(never()).refresh(any(), any())
    }

    @Test
    fun should_show_alcohol() = runTest(testDispatcher) {
        // Given
        viewModel = ProductShelvesViewModel(
            repository = repository,
            parentCategory = category1.copy(isPresentAlcoholProduct = true),
            backgroundDispatcher = testDispatcher,
        )
        val observable = BehaviorSubject.create<List<ProductCategory>>()
        given(repository.observeCategories(any())).willReturn(observable)
        // WHEN
        launch(testDispatcher) {
            observable.onNext(listOf(category2))
        }
        advanceUntilIdle()
        // Then
        viewModel.state.test {
            val nextItem = awaitItem()
            Truth.assertThat(nextItem).isInstanceOf(Success::class.java)
            val result: ShelvesUiData = (nextItem as Success).data
            Truth.assertThat(result.showShelfAlcohol).isTrue()
        }
        then(repository).should(never()).refresh(any(), any())
    }

    @Test
    fun should_filer_other_contributionTile() = runTest(testDispatcher) {
        // Given
        viewModel = ProductShelvesViewModel(
            repository = repository,
            parentCategory = category1.copy(
                isPresentAlcoholProduct = true,
                contributionTiles = listOf(
                    brandTileFixture, listTileFixture,
                ),
            ),
            backgroundDispatcher = testDispatcher,
        )
        val observable = BehaviorSubject.create<List<ProductCategory>>()
        given(repository.observeCategories(any())).willReturn(observable)
        // WHEN
        launch(testDispatcher) {
            observable.onNext(listOf(category2))
        }
        advanceUntilIdle()
        // Then
        viewModel.state.test {
            val nextItem = awaitItem()
            Truth.assertThat(nextItem).isInstanceOf(Success::class.java)
            val result: ShelvesUiData = (nextItem as Success).data
            Truth.assertThat(result.navigationTiles).isEmpty()
        }
        then(repository).should(never()).refresh(any(), any())
    }

    @Test
    fun should_show_navigationTile() = runTest(testDispatcher) {
        // Given
        viewModel = ProductShelvesViewModel(
            repository = repository,
            parentCategory = category1.copy(
                isPresentAlcoholProduct = true,
                contributionTiles = listOf(
                    brandTileFixture, listTileFixture, navigationTileFixture,
                ),
            ),
            backgroundDispatcher = testDispatcher,
        )
        val observable = BehaviorSubject.create<List<ProductCategory>>()
        given(repository.observeCategories(any())).willReturn(observable)
        // WHEN
        launch(testDispatcher) {
            observable.onNext(listOf(category2))
        }
        advanceUntilIdle()
        // Then
        viewModel.state.test {
            val nextItem = awaitItem()
            Truth.assertThat(nextItem).isInstanceOf(Success::class.java)
            val result: ShelvesUiData = (nextItem as Success).data
            Truth.assertThat(result.navigationTiles).isNotNull()
        }
        then(repository).should(never()).refresh(any(), any())
    }
}
