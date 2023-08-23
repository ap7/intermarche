package com.intermarche.moninter.ui.checkout.packages

import android.content.SharedPreferences
import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.cart.ShippingTypeEnum.EXP
import com.intermarche.moninter.domain.cart.ShippingTypeEnum.RETPDV
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType.MKP
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package.PackageItem
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package.ShippingType
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.ui.widget.CartHeaderViewModel
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class SellerPackagesViewModelTest {
    @Mock
    private lateinit var prefsMock: SharedPreferences

    @Mock
    private lateinit var mainViewModel: PackagesSellerMainViewModel

    @Mock
    lateinit var chooseDeliveryUseCase: ChooseDeliveryUseCase

    @Mock
    lateinit var totalCommandUseCase: TotalCommandUseCase

    @Before
    fun setup() {
        MockitoAnnotations.initMocks(this)
        FeatureFlippingLocal.init(prefsMock)
    }

    @Test
    fun should_well_format_pack() {
        val packageItems = listOf(packagesItem, packagesItem.copy(id = "2", quantity = 3))
        val cartItems = listOf(
            cartItem.copy(product = productData.domain.product.copy(itemId = "1", label = "test1")),
            cartItem.copy(product = productData.domain.product.copy(itemId = "2", label = "test2")),
        )

        given(chooseDeliveryUseCase.getSellerPackages(seller.id)).willReturn(
            listOf(
                Package(
                    leadTimeToShip = 10,
                    pickedShippingType = null,
                    allowedShippingTypes = listOf(
                        shippingType,
                        shippingType.copy(type = EXP),
                    ),
                    items = packageItems,
                ),
            ),
        )
        given(mainViewModel.getCurrentCartIndex()).willReturn(1)

        given(chooseDeliveryUseCase.zipWithCartItems(seller.id, packageItems)).willReturn(
            packageItems.zip(cartItems),
        )

        given(totalCommandUseCase.sellerCount).willReturn(2)
        given(totalCommandUseCase.getProductCount(seller.id)).willReturn(2)

        val viewModel = SellerPackagesViewModel(
            seller = seller,
            mainViewModel = mainViewModel,
            totalCommandUseCase = totalCommandUseCase,
            chooseDeliveryUseCase = chooseDeliveryUseCase,
        )

        Truth.assertThat(viewModel.autoBindedViewModels[0]).isEqualTo(
            CartHeaderViewModel(
                sellerId = "1",
                price = 1000.0,
                sellerName = "Boutique de test",
                cartNumber = 1,
                productCount = 2,
                clearCart = null,
                cartsCount = 2,
            ),
        )
        Truth.assertThat(viewModel.autoBindedViewModels[1]).isEqualTo(SellerPackageHeader(1))
        Truth.assertThat(
            viewModel.autoBindedViewModels.count
                { it is SellerPackageProductItem && it.label.toString() == "test1" },
        ).isEqualTo(0)
        Truth.assertThat(
            viewModel.autoBindedViewModels.count
                { it is SellerPackageProductItem && it.label.toString() == "test2" },
        ).isEqualTo(0)
        Truth.assertThat(
            viewModel.autoBindedViewModels.count
                { it is ShippingPackageChoosePackageItemViewModel },
        ).isEqualTo(2)
    }

    companion object {
        val productData = Data()
        val seller = CartSeller(id = "1", name = "Boutique de test", amount = 1000.0)
        val cartItem = ShoppingCart.Item(
            product = productData.domain.product,
            price = 100.0,
            seller = seller,
            acceptsSubstitution = false,
            comment = "",
            isSynced = true,
            offerId = "1000",
            quantityIncrementCount = 2,
        )
        val packagesItem =
            PackageItem(id = "1", amount = 100.0, quantity = 2, catalog = MKP, unitPrice = "100.0")
        val shippingType = ShippingType(type = RETPDV, price = 10.0, name = "Retrait Pdv")
    }
}
