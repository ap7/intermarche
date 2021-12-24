package com.intermarche.moninter.ui.product.universes

import android.os.Build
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
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ProductUniversesViewModelTest {

    private lateinit var useCase: GetUniversesUseCase
    private lateinit var viewModel: ProductUniversesViewModel
    private lateinit var productData: productData
    private lateinit var storeData: storeData
    private lateinit var dynamicUiUseCase: GetDynamicUiUseCase
    private lateinit var storesManager: UserStoresManager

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
        viewModel = ProductUniversesViewModel(useCase, dynamicUiUseCase, storesManager, mock())
    }

    @Test
    fun should_observe_universes() {
        // Given
        val observable: Observable<GetUniversesUseCaseResult> =
            Observable.just(GetUniversesUseCaseResult.SuccessResult(null, listOf(category), false))
        given(useCase.execute(any(), any(), any())).willReturn(observable)
        given(
            dynamicUiUseCase.getCategoryDynamicUi(
                "2",
                DYNAMIC_UI_TYPE.RAYON
            )
        ).willReturn(Single.just(empty()))
        viewModel.observeCategories()
        // Then
        Truth.assertThat(viewModel.models).hasSize(1)
        Truth.assertThat(viewModel.models[0].name).isEqualTo("name")
    }

    @Test
    fun should_remove_empty_view() {
        // Given
        val single: Observable<GetUniversesUseCaseResult> =
            Observable.just(GetUniversesUseCaseResult.SuccessResult(null, listOf(category), false))
        given(useCase.execute(any(), any(), any())).willReturn(single)
        given(
            dynamicUiUseCase.getCategoryDynamicUi(
                "2",
                DYNAMIC_UI_TYPE.RAYON
            )
        ).willReturn(Single.just(empty()))
        viewModel.empty.set(true)
        viewModel.observeCategories()

        // Then
        Truth.assertThat(viewModel.models).hasSize(1)
        Truth.assertThat(viewModel.models[0].name).isEqualTo("name")
        Truth.assertThat(viewModel.empty.get()).isFalse()
    }

    @Test
    fun should_refesh_after_changeStore() {
        // Given
        val observable: Observable<GetUniversesUseCaseResult> =
            Observable.just(GetUniversesUseCaseResult.SuccessResult(null, listOf(category), false))
        given(useCase.execute(any(), any(), any())).willReturn(observable)
        given(
            dynamicUiUseCase.getCategoryDynamicUi(
                "2",
                DYNAMIC_UI_TYPE.RAYON
            )
        ).willReturn(Single.just(empty()))
        viewModel.noEcommerceViewHolder.onChangeStoreClicked()
        Truth.assertThat(viewModel.forceRefresh).isTrue()
        viewModel.observeCategories()

        // Then
        Truth.assertThat(viewModel.models).hasSize(1)
        Truth.assertThat(viewModel.models[0].name).isEqualTo("name")
        Truth.assertThat(viewModel.empty.get()).isFalse()
    }

    @Test
    fun should_observe_false_when_store_is_not_ecommerce() {
        // Given
        given(
            dynamicUiUseCase.getCategoryDynamicUi(
                "2",
                DYNAMIC_UI_TYPE.RAYON
            )
        ).willReturn(Single.just(empty()))
        given(useCase.execute(any(), any(), any())).willReturn(
            Observable.just(
                NoEcommerceStoreResult
            )
        )
        // When
        viewModel.observeCategories()

        // Then
        Truth.assertThat(viewModel.noEcommerceViewHolder.visible.get()).isTrue()
    }
}

private val category = ProductCategory(2, "name", "url", 2, false)
