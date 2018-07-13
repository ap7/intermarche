package com.intermarche.moninter.ui.checkout.auth

import com.google.android.gms.signin.SignIn
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.ui.store.Data
import com.intermarche.moninter.domain.store.user.UserShouldChooseBetween
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.given
import io.reactivex.Observable
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class CheckoutAuthenticationViewModelTest {

    private lateinit var checkoutAuthenticationViewModel: CheckoutAuthenticationViewModel

    @Mock
    private lateinit var appLifeCycleSyncer: AppLifecycleSyncer
    @Mock
    private lateinit var storesManager: UserStoresManager
    @Mock
    private lateinit var shoppingCart: ShoppingCart

    private var store = Data.Domain().store

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        checkoutAuthenticationViewModel = CheckoutAuthenticationViewModel(appLifeCycleSyncer = appLifeCycleSyncer, shoppingCart = shoppingCart, storesManager = storesManager)

    }

    @Test
    fun should_isStorePresent_equal_true_and_hasCartChanged_equal_true_when_storePresent_is_returned_and_cart_has_changed() {
        //Given
        given(appLifeCycleSyncer.observeLifecycleEventResult()).willReturn(Observable.just(AppLifecycleSyncer.Event.SignIn().apply{consumeEvent()}))
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store)))
        given(shoppingCart.hasContentChanged).willReturn(true)

        //When
        val test = checkoutAuthenticationViewModel.observeShopOrCartUpdates().test()

        //Then
        test.assertNoErrors()
            .assertValueCount(1)
            .assertValueAt(0) { (hasCartChanged, isStorePresent) -> hasCartChanged && isStorePresent }
    }

    @Test
    fun should_isStorePresent_equal_false_and_hasCartChanged_equal_false_when_storePresent_is_not_returned_and_cart_has_not_changed() {
        //Given
        given(appLifeCycleSyncer.observeLifecycleEventResult()).willReturn(Observable.just(AppLifecycleSyncer.Event.SignIn().apply{consumeEvent()}))
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(UserShouldChooseBetween(listOf(store, store))))
        given(shoppingCart.hasContentChanged).willReturn(false)

        //When
        val test = checkoutAuthenticationViewModel.observeShopOrCartUpdates().test()

        //Then
        test.assertNoErrors()
            .assertValueCount(1)
            .assertValueAt(0) { (hasCartChanged, hasStoreChanged) -> !hasCartChanged && !hasStoreChanged }
    }


}

