package com.intermarche.moninter.ui.checkout.auth

import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserShouldChooseBetween
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.product.Data.Domain
import com.intermarche.moninter.ui.store.Data
import com.intermarche.moninter.utils.check
import com.intermarche.moninter.utils.given
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class CheckoutAuthenticationViewModelTest {

    private lateinit var checkoutAuthenticationViewModel: CheckoutAuthenticationViewModel

    @Mock
    private lateinit var storesManager: UserStoresManager

    @Mock
    private lateinit var shoppingCart: ShoppingCart

    private var store = Data.Domain().store

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        checkoutAuthenticationViewModel = CheckoutAuthenticationViewModel(
            shoppingCart = shoppingCart,
            storesManager = storesManager
        )
        given(shoppingCart.observeItems(ITM)).willReturn(Observable.just(emptyList()))
    }

    @Test
    fun should_isStorePresent_equal_true_and_hasCartChanged_equal_true_when_storePresent_is_returned_and_cart_has_changed() {
        // Given
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store)))
        val cart = BehaviorSubject.createDefault<Collection<Item>>(emptyList())
        given(shoppingCart.observeItems(ITM)).willReturn(cart)

        // When
        val test = checkoutAuthenticationViewModel.observeShopOrCartUpdates().test()
        cart.onNext(listOf(Item(Domain().product, 1, false, true)))

        // Then
        test.assertNoErrors()
            .assertValueCount(2)
            .check(1) { (hasCartChanged, isStorePresent) ->
                assertTrue("Cart should have changed", hasCartChanged)
                assertTrue("Store should be present", isStorePresent)
            }
    }

    @Test
    fun should_isStorePresent_equal_false_and_hasCartChanged_equal_false_when_storePresent_is_not_returned_and_cart_has_not_changed() {
        // Given
        given(storesManager.observeStoreStatus()).willReturn(
            Observable.just(
                UserShouldChooseBetween(
                    listOf(store, store)
                )
            )
        )

        // When
        val test = checkoutAuthenticationViewModel.observeShopOrCartUpdates().test()

        // Then
        test.assertNoErrors()
            .assertValueCount(1)
            .check(0) { (hasCartChanged, hasStoreChanged) ->
                assertFalse("Cart should not have changed", hasCartChanged)
                assertFalse("Store should not have changed", hasStoreChanged)
            }
    }
}
