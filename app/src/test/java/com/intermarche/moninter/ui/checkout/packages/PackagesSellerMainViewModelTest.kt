package com.intermarche.moninter.ui.checkout.packages

import android.content.SharedPreferences
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import io.reactivex.Observable
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class PackagesSellerMainViewModelTest {
    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var prefsMock: SharedPreferences

    @Mock
    lateinit var chooseDeliveryUseCase: ChooseDeliveryUseCase

    @Mock
    lateinit var totalCommandUseCase: TotalCommandUseCase

    @Mock
    lateinit var tagManager: TagManager

    @Before
    fun setup() {
        FeatureFlippingLocal.init(prefsMock)
        given(totalCommandUseCase.totalPayable).willReturn(Observable.just(0.0))
    }

    @Test
    fun should_take_in_account_itm_cart() {
        given(chooseDeliveryUseCase.mkpSellers).willReturn(
            setOf(
                CartSeller(id = "1", name = "boutique de test", amount = 1000.0)
            )
        )

        val mainViewModel = PackagesSellerMainViewModel(
            chooseDeliveryUseCase,
            totalCommandUseCase,
            tagManager
        )

        given(chooseDeliveryUseCase.hasItmDeliveries).willAnswer { true }
        Truth.assertThat(mainViewModel.getCurrentCartIndex()).isEqualTo(2)

        given(chooseDeliveryUseCase.hasItmDeliveries).willAnswer { false }
        Truth.assertThat(mainViewModel.getCurrentCartIndex()).isEqualTo(1)
    }

    @Test
    fun should_remove_picked_packages_be_removed_when_back() {
        given(chooseDeliveryUseCase.mkpSellers).willReturn(
            setOf(
                CartSeller(id = "1", name = "boutique de test", amount = 100.0),
                CartSeller(id = "2", name = "boutique de test", amount = 1000.0)
            )
        )

        val mainViewModel = PackagesSellerMainViewModel(
            chooseDeliveryUseCase,
            totalCommandUseCase,
            tagManager
        )

        mainViewModel.cartFooterViewModel.clickAction?.invoke()
        mainViewModel.onBack()
        Mockito.verify(chooseDeliveryUseCase).clearCartSellerPickedPackage(
            eq(
                CartSeller(
                    id = "1",
                    name = "boutique de test",
                    amount = 100.0
                )
            )
        )
        Truth.assertThat(mainViewModel.recapItems.count()).isEqualTo(0)

        mainViewModel.onBack()

        Mockito.verify(chooseDeliveryUseCase).dropCartSellerPickedPackages()

        Truth.assertThat(
            chooseDeliveryUseCase.getCartSellerPickedPackages(
                CartSeller(
                    id = "1",
                    name = "boutique de test",
                    amount = 100.0
                )
            )
        ).isEmpty()
        Truth.assertThat(
            chooseDeliveryUseCase.getCartSellerPickedPackages(
                CartSeller(
                    id = "2",
                    name = "boutique de test 2",
                    amount = 100.0
                )
            )
        ).isEmpty()
    }
}
