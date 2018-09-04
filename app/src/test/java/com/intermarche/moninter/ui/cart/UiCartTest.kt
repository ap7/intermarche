package com.intermarche.moninter.ui.cart

import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartModel
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.utils.mock
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Currency
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class UiCartTest {

    private val currency = Currency.getInstance("EUR")
    private val locale = Locale.FRANCE
    private val resources = AndroidResources(RuntimeEnvironment.application)

    private val productData = Data().domain


    @Test
    fun should_map_model_to_ui_cart() {
        //given
        val model = ShoppingCartModel(price = 8.34,
                                      itemCount = 2,
                                      products = emptyList(),
                                      totalLoyaltyCardBenefit = null,
                                      totalDiscount = null,
                                      hasProductsChanged = false)
        val expected = UiCart(
                price = "8,34 €",
                itemCount = "2 articles",
                items = emptyList(),
                benefits = null,
                uiSubstitution = null
        )
        //when
        val uiCart = model.toUiCart(locale = locale,
                                    currency = currency,
                                    resources = resources,
                                    userHasLoyaltyCard = false,
                                    isUserSignedIn = false)
        //then
        Truth.assertThat(uiCart).isEqualTo(expected)
    }

    @Test
    fun should_have_substitution_header_when_accepts_substitution_and_user_signed() {
        //given
        val product1 = productData.product.copy(ean13 = "1", isSubstitutable = true, pricePerUnit = 2.20)
        val product2 = productData.product.copy(ean13 = "2", isSubstitutable = true, pricePerUnit = 3.66)
        val product3 = productData.product.copy(ean13 = "3", isSubstitutable = false, pricePerUnit = 2.48)

        val item1 = ShoppingCart.Item.create(product = product1,
                                             units = 1,
                                             acceptsSubstitution = true)

        val item2 = ShoppingCart.Item.create(product = product2,
                                             units = 1,
                                             acceptsSubstitution = true)

        val item3 = ShoppingCart.Item.create(product = product3,
                                             units = 1,
                                             acceptsSubstitution = false)

        val model = ShoppingCartModel(price = 8.34,
                                      itemCount = 3,
                                      products = listOf(item1, item2, item3),
                                      totalLoyaltyCardBenefit = 2.20,
                                      totalDiscount = 1.69,
                                      hasProductsChanged = false)
        val expected = UiCart(
                price = "8,34 €",
                itemCount = "3 articles",
                items = mock(),
                benefits = null,
                uiSubstitution = UiSubstitution(true, 2)
        )
        //when
        val uiCart = model.toUiCart(locale = locale,
                                    currency = currency,
                                    resources = resources,
                                    userHasLoyaltyCard = false,
                                    isUserSignedIn = true)
        //then
        Truth.assertThat(uiCart.uiSubstitution).isEqualTo(expected.uiSubstitution)
    }

    @Test
    fun should_have_substitution_header_when_refuses_substitution_and_user_signed() {
        //given
        val product1 = productData.product.copy(ean13 = "1", isSubstitutable = true, pricePerUnit = 2.20)
        val product2 = productData.product.copy(ean13 = "2", isSubstitutable = true, pricePerUnit = 3.66)
        val product3 = productData.product.copy(ean13 = "3", isSubstitutable = false, pricePerUnit = 2.48)

        val item1 = ShoppingCart.Item.create(product = product1,
                                             units = 1,
                                             acceptsSubstitution = false)

        val item2 = ShoppingCart.Item.create(product = product2,
                                             units = 1,
                                             acceptsSubstitution = false)

        val item3 = ShoppingCart.Item.create(product = product3,
                                             units = 1,
                                             acceptsSubstitution = false)

        val model = ShoppingCartModel(price = 8.34,
                                      itemCount = 3,
                                      products = listOf(item1, item2, item3),
                                      totalLoyaltyCardBenefit = 2.20,
                                      totalDiscount = 1.69,
                                      hasProductsChanged = false)
        val expected = UiCart(
                price = "8,34 €",
                itemCount = "3 articles",
                items = mock(),
                benefits = null,
                uiSubstitution = UiSubstitution(false, 0)
        )
        //when
        val uiCart = model.toUiCart(locale = locale,
                                    currency = currency,
                                    resources = resources,
                                    userHasLoyaltyCard = false,
                                    isUserSignedIn = true)
        //then
        Truth.assertThat(uiCart.uiSubstitution).isEqualTo(expected.uiSubstitution)
    }

    @Test
    fun should_not_have_substitution_header_when_user_not_signed() {
        //given
        val model = ShoppingCartModel(price = 8.34,
                                      itemCount = 3,
                                      products = emptyList(),
                                      totalLoyaltyCardBenefit = 2.20,
                                      totalDiscount = 1.69,
                                      hasProductsChanged = false)
        //when
        val uiCart = model.toUiCart(locale = locale,
                                    currency = currency,
                                    resources = resources,
                                    userHasLoyaltyCard = false,
                                    isUserSignedIn = false)
        //then
        Truth.assertThat(uiCart.uiSubstitution).isNull()
    }
}