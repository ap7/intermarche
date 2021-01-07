package com.intermarche.moninter.ui.checkout.packages

import android.content.SharedPreferences
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.cart.ShippingTypeEnum.RETPDV
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package.ShippingType
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers.anyObject
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner
import java.util.UUID


@RunWith(MockitoJUnitRunner::class)
class PackagesSellerMainViewModelTest {
    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()
    @Mock private lateinit var prefsMock: SharedPreferences
    @Mock lateinit var checkoutViewModel: CheckoutViewModel

    @Before
    fun setup() {
        given(checkoutViewModel.form).willAnswer { CheckoutViewModel.CheckoutFormModel(null, mock()) }

        FeatureFlippingLocal.init(prefsMock)
    }

    @Test
    fun should_take_in_account_itm_cart() {
        val mainViewModel = PackagesSellerMainViewModel(cartSellers = setOf(CartSeller(id = "1", name = "boutique de test", amount = 1000.0)), checkoutViewModel = checkoutViewModel)
        given(checkoutViewModel.isItmCartPresent()).willAnswer { true }
        Truth.assertThat(mainViewModel.getCurrentCartIndex()).isEqualTo(2)
        given(checkoutViewModel.isItmCartPresent()).willAnswer { false }
        Truth.assertThat(mainViewModel.getCurrentCartIndex()).isEqualTo(1)

    }

    @Test
    fun should_remove_picked_packages_be_removed_when_back() {

        val mainViewModel = PackagesSellerMainViewModel(cartSellers = setOf(CartSeller(id = "1", name = "boutique de test", amount = 100.0), CartSeller(id = "2", name = "boutique de test", amount = 1000.0)), checkoutViewModel = checkoutViewModel)
        mainViewModel.pickedPackages = listOf(Package(id = UUID.randomUUID(), allowedShippingTypes = mock(), pickedShippingType = ShippingType(RETPDV, "RETPDV", price = 10.0), items = mock(), leadTimeToShip = 13))
        mainViewModel.cartFooterViewModel.clickAction?.invoke()
        Truth.assertThat(mainViewModel.pickedPackages).isEmpty()
        mainViewModel.onBack()
        Mockito.verify(checkoutViewModel).clearCartSellerPickedPackage(eq(CartSeller(id = "1", name = "boutique de test", amount = 100.0)))
        Truth.assertThat(mainViewModel.recapItems.count()).isEqualTo(0)

        mainViewModel.onBack()

        Mockito.verify(checkoutViewModel).dropCartSellerPickedPackages()

        Truth.assertThat(checkoutViewModel.getCartSellerPickedPackages(CartSeller(id = "1", name = "boutique de test", amount = 100.0))).isEmpty()
        Truth.assertThat(checkoutViewModel.getCartSellerPickedPackages(CartSeller(id = "2", name = "boutique de test 2", amount = 100.0))).isEmpty()
    }


}

