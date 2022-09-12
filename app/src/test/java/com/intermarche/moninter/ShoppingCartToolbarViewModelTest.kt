package com.intermarche.moninter

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.cart.CartsState
import com.intermarche.moninter.domain.cart.CartsStateUseCase
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.ShoppingCartToolbarViewModel
import com.intermarche.moninter.ui.shared.logic.SearchType.SCAN_ONLY
import com.intermarche.moninter.ui.shared.logic.SearchType.TEXT_AND_SCAN
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.store.Data
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner.Silent::class)
class ShoppingCartToolbarViewModelTest {
    @OptIn(ExperimentalCoroutinesApi::class)
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    @Mock
    lateinit var mockPrefs: SharedPreferences

    @Mock
    lateinit var storesManager: UserStoresManager

    @Mock
    lateinit var cartsStateUseCase: CartsStateUseCase

    private val cartsState = MutableStateFlow<CartsState>(CartsState.EmptyCart)
    private lateinit var storeData: Data

    private lateinit var viewModel: ShoppingCartToolbarViewModel

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(mockPrefs)

        storeData = Data()

        given(cartsStateUseCase.cartsState).willReturn(cartsState)
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(StorePresent(storeData.domain.store))
        )
        viewModel = ShoppingCartToolbarViewModel(storesManager, cartsStateUseCase)
    }

    @Test
    fun should_observe_TEXT_SCAN_when_store_is_ecommerce() {
        // Given
        val store = storeData.domain.store
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    store.copy(
                        eCommerceServices = listOf(mock())
                    )
                )
            )
        )
        // when
        viewModel.updateToolbar()

        // Then
        Truth.assertThat(viewModel.searchType.get()).isEqualTo(TEXT_AND_SCAN)
        Truth.assertThat(viewModel.searchType.get()?.visibleToolbar).isTrue()
    }

    @Test
    fun should_observe_TEXT_SCAN_when_store_is_non_ecommerce() {
        // Given
        val store = storeData.domain.store
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                StorePresent(
                    store.copy(
                        eCommerceServices = emptyList()
                    )
                )
            )
        )
        // when
        viewModel.updateToolbar()

        // Then
        Truth.assertThat(viewModel.searchType.get()).isEqualTo(SCAN_ONLY)
        Truth.assertThat(viewModel.searchType.get()?.visibleToolbar).isTrue()
    }

    @Test
    fun should_observe_empty_shopping_when_cart_is_empty() = runTest {
        // Given
        cartsState.emit(CartsState.EmptyCart)

        // when
        viewModel.updateToolbar()
        // then
        Truth.assertThat(viewModel.shoppingCartToolbarModel.get())
            .isEqualTo(ToolbarShoppingCartSummary.Model.EmptyCart)
    }

    @Test
    fun should_observe_UnavailableCart_when_is_store_is_non_ecommerce() = runTest {
        // Given
        cartsState.emit(CartsState.UnavailableCart)

        // when
        viewModel.updateToolbar()
        // then
        Truth.assertThat(viewModel.shoppingCartToolbarModel.get())
            .isEqualTo(ToolbarShoppingCartSummary.Model.UnavailableCart)
    }

    @Test
    fun should_observe_FilledCart_when_is_store_is_non_ecommerce() = runTest {
        // Given
        cartsState.emit(CartsState.FilledCart(itemsCount = 3, balance = 3.4))

        // when
        viewModel.updateToolbar()

        // then
        Truth.assertThat(
            viewModel.shoppingCartToolbarModel.get() is ToolbarShoppingCartSummary.Model.FilledCart
        ).isTrue()

        (viewModel.shoppingCartToolbarModel.get() as? ToolbarShoppingCartSummary.Model.FilledCart)?.let { model ->
            assertEquals(3, model.productCount)
            assertEquals("3,40 €", model.price)
        }
    }
}
