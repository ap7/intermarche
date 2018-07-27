package com.intermarche.moninter.ui.cart

import android.content.Context
import android.provider.Contacts.Intents.UI
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.ui.cart.view.Header
import com.intermarche.moninter.ui.cart.view.processList
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class FilledCartViewTest {

    private lateinit var context: Context
    private lateinit var data: Data

    @Before
    fun before() {
        context = RuntimeEnvironment.application
        data = Data()
    }

    @Test
    fun should_process_items() {
        // Given
        val item1 = createUiItem("1", 102, true)
        val item2 = createUiItem("2", 100, false)
        val item3 = createUiItem("3", 100, true)
        val item4 = createUiItem("4", 102, true)
        val item5 = createUiItem("5", 101, false)
        val item6 = createUiItem("6", 102, true)
        val item7 = createUiItem("7", 100, true)
        val item8 = createUiItem("8", 101, true)
        val cartItems = listOf(item1,
                               item2,
                               item3,
                               item4,
                               item5,
                               item6,
                               item7,
                               item8)
        val cart = UiCart(price = "1.0",
                          itemCount = "12",
                          items = cartItems,
                          benefits = null)
        val universes = listOf(UiUniverse(100, "nom1"),
                               UiUniverse(101, "nom2"),
                               UiUniverse(102, "nom3"))
        val expectedItems = listOf(Header("nom1", "nom1 (2)"),
                                   item3,
                                   item7,
                                   Header("nom2", "nom2 (1)"),
                                   item8,
                                   Header("nom3", "nom3 (3)"),
                                   item1,
                                   item4,
                                   item6,
                                   Header("x-unavailable_products", "Produits indisponibles (2)"),
                                   item2,
                                   item5)
        // When
        val processedItems = processList(cart, universes, context)
        // Then
        Truth.assertThat(processedItems).isEqualTo(expectedItems)
    }

    @Test
    fun should_process_items_even_when_some_universes_are_missing() {
        // Given
        val item1 = createUiItem("1", 102, true)
        val item2 = createUiItem("2", 100, false)
        val item3 = createUiItem("3", 100, true)
        val item4 = createUiItem("4", 102, true)
        val item5 = createUiItem("5", 101, false)
        val item6 = createUiItem("6", 102, true)
        val item7 = createUiItem("7", 100, true)
        val item8 = createUiItem("8", 101, true)
        val cartItems = listOf(item1,
                               item2,
                               item3,
                               item4,
                               item5,
                               item6,
                               item7,
                               item8)
        val cart = UiCart(price = "1.0",
                          itemCount = "12",
                          items = cartItems,
                          benefits = null)
        val universes = listOf(
                // =========!!! Universe 100 is missing !!! ==========
                UiUniverse(101, "nom2"),
                UiUniverse(102, "nom3"))
        val expectedItems = listOf(Header("nom2", "nom2 (1)"),
                                   item8,
                                   Header("nom3", "nom3 (3)"),
                                   item1,
                                   item4,
                                   item6,
                                   Header("Autres", "Autres (2)"),
                                   item3,
                                   item7,
                                   Header("x-unavailable_products", "Produits indisponibles (2)"),
                                   item2,
                                   item5)
        // When
        val processedItems = processList(cart, universes, context)
        // Then
        Truth.assertThat(processedItems).isEqualTo(expectedItems)
    }

    @Test
    fun should_process_benefits() {
        // Given
        val benefits = UiBenefits("1", "2", true)
        val expectedItems = listOf(benefits)
        val cart = UiCart(price = "1.0",
                          itemCount = "12",
                          items = emptyList(),
                          benefits = benefits)
        // When
        val processedItems = processList(cart, emptyList(), context)
        // Then
        Truth.assertThat(processedItems).isEqualTo(expectedItems)
    }

    @Test
    fun should_process_no_benefits() {
        // Given
        val expectedItems = emptyList<MixedDelegate.Item>()
        val cart = UiCart(price = "1.0",
                          itemCount = "12",
                          items = emptyList(),
                          benefits = null)
        // When
        val processedItems = processList(cart, emptyList(), context)
        // Then
        Truth.assertThat(processedItems).isEqualTo(expectedItems)
    }

    @Test
    fun should_not_return_products_absents_in_pdv_when_cart_has_absents_products() {
        //Given
        val item1 = createUiItem("1", 102, true, isAvailableInStore = true)
        val item2 = createUiItem("2", 100, false, isAvailableInStore = true)
        val item3 = createUiItem("3", 100, true, isAvailableInStore = true)
        val item4 = createUiItem("4", 102, true, isAvailableInStore = true)
        val item5 = createUiItem("5", 101, false, isAvailableInStore = false)
        val item6 = createUiItem("6", 102, true, isAvailableInStore = true)
        val item7 = createUiItem("7", 100, true, isAvailableInStore = false)
        val item8 = createUiItem("8", 101, true, isAvailableInStore = true)
        val cartItems = listOf(item1,
                               item2,
                               item3,
                               item4,
                               item5,
                               item6,
                               item7,
                               item8)
        val cart = UiCart(price = "1.0",
                          itemCount = "12",
                          items = cartItems,
                          benefits = null)
        val universes = listOf(
                // =========!!! Universe 100 is missing !!! ==========
                UiUniverse(101, "nom2"),
                UiUniverse(102, "nom3"))
        val expectedItems = listOf(Header("nom2", "nom2 (1)"),
                                   item8,
                                   Header("nom3", "nom3 (3)"),
                                   item1,
                                   item4,
                                   item6,
                                   Header("Autres", "Autres (1)"),
                                   item3,
                                   Header("x-unavailable_products", "Produits indisponibles (1)"),
                                   item2)
        //When
        // When
        val processedItems = processList(cart, universes, context)
        // Then
        Truth.assertThat(processedItems).isEqualTo(expectedItems)
    }

    private fun createUiItem(id: String,
                             universeId: Int,
                             isAvailable: Boolean,
                             isAvailableInStore: Boolean = true) = UiCartItem(ShoppingCart.Item.create(data.domain.product.copy(universeId = universeId), 2, true),
                                                                              id = id,
                                                                              description = "",
                                                                              conditioning = "",
                                                                              imageUrl = null,
                                                                              quantity = "",
                                                                              productPrice = "",
                                                                              totalPrice = mock(),
                                                                              totalInitialPrice = null,
                                                                              volume = null,
                                                                              benefit = null,
                                                                              isAvailable = isAvailable,
                                                                              isAvailableInStore = isAvailableInStore,
                                                                              collector = null
    )


}
