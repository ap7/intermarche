package com.intermarche.moninter

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.ShoppingCartToolbarViewModel
import com.intermarche.moninter.ui.checkout.packages.SellerPackagesViewModelTest.Companion.productData
import com.intermarche.moninter.ui.shared.logic.SearchType.NOT_AVAILABLE
import com.intermarche.moninter.ui.shared.logic.SearchType.SCAN_ONLY
import com.intermarche.moninter.ui.shared.logic.SearchType.TEXT_AND_SCAN
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.store.Data
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner.Silent::class)
class ShoppingCartToolbarViewModelTest {
    @Mock
    lateinit var mockPrefs: SharedPreferences

    @Mock
    lateinit var storesManager: UserStoresManager

    @Mock
    lateinit var shoppingCart: ShoppingCart
    private lateinit var storeData: Data
    private lateinit var viewModel: ShoppingCartToolbarViewModel

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(mockPrefs)
        viewModel = ShoppingCartToolbarViewModel(shoppingCart, storesManager)
        storeData = Data()
    }

    @Test
    fun should_observe_TEXT_SCAN_when_store_is_ecommerce_ff_scan_extend_on() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getScanExtendedId(),
                false
            )
        ).willAnswer { true }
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
    fun should_observe_TEXT_SCAN_when_store_is_ecommerce_ff_scan_extend_off() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getScanExtendedId(),
                false
            )
        ).willAnswer { false }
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
    fun should_observe_TEXT_SCAN_when_store_is_non_ecommerce_ff_scan_extend_on() {
        // Given
        given(
            mockPrefs.getBoolean(
                eq(FeatureFlippingConfig.getScanExtendedId()),
                any()
            )
        ).willAnswer { true }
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
    fun should_observe_TEXT_SCAN_when_store_is_non_ecommerce_ff_scan_extend_off() {
        // Given
        given(
            mockPrefs.getBoolean(
                FeatureFlippingConfig.getScanExtendedId(),
                false
            )
        ).willAnswer { false }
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
        Truth.assertThat(viewModel.searchType.get()).isEqualTo(NOT_AVAILABLE)
        Truth.assertThat(viewModel.searchType.get()?.visibleToolbar).isFalse()
    }

    @Test
    fun should_observe_empty_shopping_when_cart_is_empty() {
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
        given(shoppingCart.observeToolbar()).willReturn(
            Observable.create {
                it.onNext(0)
            }
        )

        // when
        viewModel.updateToolbar()
        // then
        Truth.assertThat(viewModel.shoppingCartToolbarModel.get())
            .isEqualTo(ToolbarShoppingCartSummary.Model.EmptyCart)
    }

    @Test
    fun should_observe_UnavailableCart_when_is_store_is_non_ecommerce() {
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
        given(shoppingCart.observeToolbar()).willReturn(
            Observable.create {
                it.onNext(0)
            }
        )

        // when
        viewModel.updateToolbar()
        // then
        Truth.assertThat(viewModel.shoppingCartToolbarModel.get())
            .isEqualTo(ToolbarShoppingCartSummary.Model.UnavailableCart)
    }

    @Test
    fun should_observe_FilledCart_when_is_store_is_non_ecommerce() {
        // Given
        // Given
        val product = productData.domain.product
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
        given(shoppingCart.observeItems(ALL)).willReturn(
            Observable.create { emitter ->
                emitter.onNext(listOf(Item(product, 1, true, true)))
            }
        )
        given(shoppingCart.observeToolbar()).willReturn(
            Observable.create { emitter ->
                emitter.onNext(1)
            }
        )

        // when
        viewModel.updateToolbar()
        // then
        Truth.assertThat(viewModel.shoppingCartToolbarModel.get() is ToolbarShoppingCartSummary.Model.FilledCart)
            .isTrue()
    }
}
