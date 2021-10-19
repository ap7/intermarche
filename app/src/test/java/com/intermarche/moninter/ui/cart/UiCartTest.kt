package com.intermarche.moninter.ui.cart

import android.content.SharedPreferences
import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Currency
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class UiCartTest {

    private val currency = Currency.getInstance("EUR")
    private val locale = Locale.FRANCE
    private val resources = AndroidResources(RuntimeEnvironment.application)

    private val productData = Data().domain

    private val mockPreferences= mock<SharedPreferences>()
    @Before
    fun setup(){
        FeatureFlippingLocal.init(mockPreferences)
    }

    @Test
    fun should_have_substitution_header_when_accepts_substitution_and_user_signed() {
        //given
        val product1 = productData.product.copy(idProduit = "1", isSubstitutable = true, pricePerUnit = 2.20)
        val product2 = productData.product.copy(idProduit = "2", isSubstitutable = true, pricePerUnit = 3.66)
        val product3 = productData.product.copy(idProduit = "3", isSubstitutable = false, pricePerUnit = 2.48)

        val item1 = Item(product = product1,
                         quantityIncrementCount = 1,
                         acceptsSubstitution = true,
                         isSynced = true,
                         comment = "")

        val item2 = Item(product = product2,
                         quantityIncrementCount = 1,
                         acceptsSubstitution = true,
                         isSynced = true,
                         comment = "")

        val item3 = Item(product = product3,
                         quantityIncrementCount = 1,
                         acceptsSubstitution = false,
                         isSynced = true,
                         comment = "")

        val expected = UiCart(
                price = "8,34 €",
                itemCount = "3 produits",
                items = mock(),
                uiSubstitution = UiSubstitution.UiSubstitutionLegacy(true, 2, true)
        )

        val shoppingCart = mock<ShoppingCart>()
        given(shoppingCart.getItems()).willReturn(listOf(item1, item2, item3))

        //when
        val uiCart = shoppingCart.getItems().toUiCart(locale = locale,
                                                      currency = currency,
                                                      resources = resources,
                                                      totalPrice = shoppingCart.totalPriceItm,
                                                      isUserSignedIn = true)
        //then
        Truth.assertThat(uiCart.uiSubstitution).isEqualTo(expected.uiSubstitution)
    }
    @Test
    fun should_have_substitution_header_when_accepts_substitution_and_user_signed_V2() {
        //given
        val product1 = productData.product.copy(idProduit = "1", isSubstitutable = true, pricePerUnit = 2.20)
        val product2 = productData.product.copy(idProduit = "2", isSubstitutable = true, pricePerUnit = 3.66)
        val product3 = productData.product.copy(idProduit = "3", isSubstitutable = false, pricePerUnit = 2.48)

        val item1 = Item(product = product1,
                quantityIncrementCount = 1,
                acceptsSubstitution = true,
                isSynced = true,
                comment = "")

        val item2 = Item(product = product2,
                quantityIncrementCount = 1,
                acceptsSubstitution = true,
                isSynced = true,
                comment = "")

        val item3 = Item(product = product3,
                quantityIncrementCount = 1,
                acceptsSubstitution = false,
                isSynced = true,
                comment = "")

        val exptedUiSubtitution = UiSubstitution.UiSubstitutionV2(true)


        val shoppingCart = mock<ShoppingCart>()
        given(shoppingCart.getItems()).willReturn(listOf(item1, item2, item3))

        //when
        val uiCart = shoppingCart.getItems().toUiCartV2(locale = locale,
                currency = currency,
                resources = resources,
                totalPrice = shoppingCart.totalPriceItm,
                isUserSignedIn = true,
        cartAcceptsSubstationOptional = Optional(true),economies = 0.0,sellerName = ITM_SELLER_NAME)
        //then
        Truth.assertThat(uiCart.uiSubstitution).isEqualTo(exptedUiSubtitution)
    }

    @Test
    fun should_have_substitution_header_when_accepts_substitution_and_not_user_signed_V2() {
        //given
        val product1 = productData.product.copy(idProduit = "1", isSubstitutable = true, pricePerUnit = 2.20)
        val product2 = productData.product.copy(idProduit = "2", isSubstitutable = true, pricePerUnit = 3.66)
        val product3 = productData.product.copy(idProduit = "3", isSubstitutable = false, pricePerUnit = 2.48)

        val item1 = Item(product = product1,
                quantityIncrementCount = 1,
                acceptsSubstitution = true,
                isSynced = true,
                comment = "")

        val item2 = Item(product = product2,
                quantityIncrementCount = 1,
                acceptsSubstitution = true,
                isSynced = true,
                comment = "")

        val item3 = Item(product = product3,
                quantityIncrementCount = 1,
                acceptsSubstitution = false,
                isSynced = true,
                comment = "")

        val exptedUiSubtitution = null


        val shoppingCart = mock<ShoppingCart>()
        given(shoppingCart.getItems()).willReturn(listOf(item1, item2, item3))

        //when
        val uiCart = shoppingCart.getItems().toUiCartV2(locale = locale,
                currency = currency,
                resources = resources,
                totalPrice = shoppingCart.totalPriceItm,
                isUserSignedIn = false,
                cartAcceptsSubstationOptional = Optional(true),economies = 0.0,sellerName = ITM_SELLER_NAME)
        //then
        Truth.assertThat(uiCart.uiSubstitution).isEqualTo(exptedUiSubtitution)
    }

    @Test
    fun should_have_substitution_header_when_refuses_substitution_and_user_signed() {
        //given
        val product1 = productData.product.copy(idProduit = "1", isSubstitutable = true, pricePerUnit = 2.20)
        val product2 = productData.product.copy(idProduit = "2", isSubstitutable = true, pricePerUnit = 3.66)
        val product3 = productData.product.copy(idProduit = "3", isSubstitutable = false, pricePerUnit = 2.48)

        val item1 = Item(product = product1,
                         quantityIncrementCount = 1,
                         acceptsSubstitution = false,
                         isSynced = true,
                         comment = "")

        val item2 = Item(product = product2,
                         quantityIncrementCount = 1,
                         acceptsSubstitution = false,
                         isSynced = true,
                         comment = "")

        val item3 = Item(product = product3,
                         quantityIncrementCount = 1,
                         acceptsSubstitution = false,
                         isSynced = true,
                         comment = "")

        val shoppingCart = mock<ShoppingCart>()

        given(shoppingCart.getItems()).willReturn(listOf(item1, item2, item3))

        val expected = UiCart(
                price = "8,34 €",
                itemCount = "3 produits",
                items = mock(),
                uiSubstitution = UiSubstitution.UiSubstitutionLegacy(true, 0, true)
        )
        //when
        val uiCart = shoppingCart.getItems().toUiCart(locale = locale,
                                                      currency = currency,
                                                      resources = resources,
                                                      totalPrice = shoppingCart.totalPriceItm,
                                                      isUserSignedIn = true)
        //then
        Truth.assertThat(uiCart.uiSubstitution).isEqualTo(expected.uiSubstitution)
    }

    @Test
    fun should_not_have_substitution_header_when_user_not_signed() {
        //given
        val shoppingCart: ShoppingCart = mock()
        given(shoppingCart.getItems()).willReturn(emptyList())

        //when
        val uiCart = shoppingCart.getItems().toUiCart(locale = locale,
                                                      currency = currency,
                                                      resources = resources,
                                                      totalPrice = shoppingCart.totalPriceItm,
                                                      isUserSignedIn = false)
        //then
        Truth.assertThat(uiCart.uiSubstitution).isNull()
    }
}
