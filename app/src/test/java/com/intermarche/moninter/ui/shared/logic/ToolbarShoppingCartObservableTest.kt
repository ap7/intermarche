package com.intermarche.moninter.ui.shared.logic

import android.content.SharedPreferences
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.product.Data as productData
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.store.Data as storeData
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test

class ToolbarShoppingCartObservableTest {

    private lateinit var shoppingCart: ShoppingCart
    private lateinit var productData: productData
    private lateinit var storeData: storeData
    private lateinit var storesManager: UserStoresManager
    private lateinit var mockPrefs: SharedPreferences

    @Before
    fun before() {
        storesManager = mock()
        shoppingCart = mock()
        productData = productData()
        storeData = storeData()
        mockPrefs = mock()
        FeatureFlippingLocal.init(mockPrefs)
    }

    @Test
    fun should_emit_empty_cart_model() {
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

        // Then
        observeShoppingCartForToolbar(storesManager, shoppingCart).test()
            .assertNotComplete()
            .assertNoErrors()
            .assertValueCount(1)
            .assertValueAt(0) { it is ToolbarShoppingCartSummary.Model.EmptyCart }
    }

    @Test
    fun should_emit_filled_cart_model() {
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

        // Then
        observeShoppingCartForToolbar(storesManager, shoppingCart).test()
            .assertNotComplete()
            .assertNoErrors()
            .assertValueAt(0) { it is ToolbarShoppingCartSummary.Model.FilledCart && it.productCount == 1 }
    }

    @Test
    fun should_emit_unavailable_cart_model() {
        // Given
        val store = storeData.domain.store
        val subject = BehaviorSubject.create<StoreStatus>()
        given(storesManager.observeStoreStatus()).willReturn(subject)
        subject.onNext(StorePresent(store.copy(eCommerceServices = emptyList())))
        // Then
        observeShoppingCartForToolbar(storesManager, shoppingCart).test()
            .assertNotComplete()
            .assertNoErrors()
            .assertValueCount(1)
            .assertValueAt(0) { it == ToolbarShoppingCartSummary.Model.UnavailableCart }
    }

    @Test
    fun should_emit_unavailable_cart_model_when_store_not_found() {
        val subject = BehaviorSubject.create<StoreStatus>()
        given(storesManager.observeStoreStatus()).willReturn(subject)
        subject.onNext(UserShouldChoose)
        observeShoppingCartForToolbar(storesManager, shoppingCart).test()
            .assertNotComplete()
            .assertNoErrors()
            .assertValueCount(1)
            .assertValueAt(0) { it == ToolbarShoppingCartSummary.Model.UnavailableCart }
    }
}
