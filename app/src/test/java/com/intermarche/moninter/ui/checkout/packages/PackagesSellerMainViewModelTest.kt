package com.intermarche.moninter.ui.checkout.packages

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.checkout.packages.SellerPackagesViewModelTest.Companion
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class PackagesSellerMainViewModelTest {
    @Mock private lateinit var prefsMock: SharedPreferences
    @Mock lateinit var checkoutViewModel:CheckoutViewModel
    @Before
    fun setup(){

        FeatureFlippingLocal.init(prefsMock)
    }
    @Test
    fun should_take_in_account_itm_cart(){
        val mainViewModel = PackagesSellerMainViewModel(cartSellers = setOf(CartSeller(id = "1",name = "boutique de test",amount = 1000.0)),checkoutViewModel = checkoutViewModel)
        given(checkoutViewModel.isItmCartPresent()).willAnswer { true }
        Truth.assertThat(mainViewModel.getCurrentCartIndex()).isEqualTo(2)
        given(checkoutViewModel.isItmCartPresent()).willAnswer { false }
        Truth.assertThat(mainViewModel.getCurrentCartIndex()).isEqualTo(1)

    }



}