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
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.ui.utils.databinding.autobind
import com.intermarche.moninter.ui.widget.CartHeaderViewModel
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations
import org.mockito.junit.MockitoJUnitRunner
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class SellerPackagesViewModelTest{
    @Mock private lateinit var prefsMock: SharedPreferences
    @Before
    fun setup(){
        MockitoAnnotations.initMocks(this)
        FeatureFlippingLocal.init(prefsMock)
    }

    @Test
    fun should_well_format_pack(){
        val viewModel = SellerPackagesViewModel(seller = CartSeller(id = "1",name = "Boutique de test",amount = 1000.0),
                                                cartNumber = 1,
                                                sellerTotal = 2,
                                                cartItems = listOf(cartItem.copy(product =productData.domain.product.copy(itemId = "1",label = "test1") ), cartItem.copy(product = productData.domain.product.copy(itemId = "2",label = "test2"))),
                                                packages = listOf(Package(leadTimeToShip=10,
                                                                          pickedShippingType = null,
                                                                          allowedShippingTypes = listOf(shippingType,
                                                                                                        shippingType.copy(type = EXP )),
                                                                          items = listOf(pagakegesItem, pagakegesItem.copy(id = "2",quantity = "3")) )))

        Truth.assertThat(viewModel.autoBindedViewModels[0]).isEqualTo(CartHeaderViewModel(sellerId = "1",price = 1000.0,sellerName = "Boutique de test",cartNumber = 1,productCount = 2 ,clearCart = null,cartsCount = 2))
        Truth.assertThat(viewModel.autoBindedViewModels[1]).isEqualTo(SellerPackageHeader(1))
        Truth.assertThat(viewModel.autoBindedViewModels.count { it is SellerPackageProductItem && it.label.toString()=="labeyrie - test1" }).isEqualTo(1)
        Truth.assertThat(viewModel.autoBindedViewModels.count { it is SellerPackageProductItem && it.label.toString()=="labeyrie - test2" }).isEqualTo(1)
        Truth.assertThat(viewModel.autoBindedViewModels.count { it is ShippingPackageChoosePackageItemViewModel }).isEqualTo(2)


    }
    companion object{
        val productData = Data()
        val seller = CartSeller(id = "1",name = "Boutique de test",amount = 1000.0)
        val cartItem =  ShoppingCart.Item(product = productData.domain.product,price = 100.0,seller = seller,acceptsSubstitution = false,comment = "",isSynced = true,offerId = "1000",quantityIncrementCount = 2)
        val pagakegesItem = PackageItem(id = "1",amount = 100.0,quantity = "2",catalog = MKP,unitPrice = "100.0")
        val shippingType = ShippingType(type = RETPDV, price = 10.0, name = "Retrait Pdv" )

    }
}

