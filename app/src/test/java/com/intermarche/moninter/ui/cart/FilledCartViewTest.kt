package com.intermarche.moninter.ui.cart

import android.content.Context
import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.cart.view.BaseFilledCartView.Header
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
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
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
                          uiSubstitution = null)
        val universes = listOf(ProductCategory(100, "nom1", "", 1, false),
                               ProductCategory(101, "nom2", "", 1, false),
                               ProductCategory(102, "nom3", "", 1, false))
        val expectedItems = listOf(Header(id = "nom1", text = "nom1 (2)", productCategory = universes[0], isAvailable = true, actionLabel = "Voir le rayon"),
                                   item3,
                                   item7,
                                   Header(id = "nom2", text = "nom2 (1)", productCategory = universes[1], isAvailable = true, actionLabel = "Voir le rayon"),
                                   item8,
                                   Header(id = "nom3", text = "nom3 (3)", productCategory = universes[2], isAvailable = true, actionLabel = "Voir le rayon"),
                                   item1,
                                   item4,
                                   item6,
                                   Header(id = "x-unavailable_products", text = "Produits indisponibles (2)", productCategory = null, isAvailable = false, actionLabel = "Tout supprimer",eventLabel = "2::5"),
                                   item2,
                                   item5)
        // When
        val processedItems = processList(cart, universes, context, null, null, ITM)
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
                          uiSubstitution = null)
        val universes = listOf(
                // =========!!! Universe 100 is missing !!! ==========
                ProductCategory(101, "nom2", "", 12, false),
                ProductCategory(102, "nom3", "", 1, false))
        val expectedItems = listOf(Header(id = "nom2", text = "nom2 (1)", productCategory = universes[0], isAvailable = true, actionLabel = "Voir le rayon"),
                                   item8,
                                   Header(id = "nom3", text = "nom3 (3)", productCategory = universes[1], isAvailable = true, actionLabel = "Voir le rayon"),
                                   item1,
                                   item4,
                                   item6,
                                   Header(id = "Autres", text = "Autres (2)", productCategory = null, isAvailable = true, actionLabel = ""),
                                   item3,
                                   item7,
                                   Header(id = "x-unavailable_products", text = "Produits indisponibles (2)", productCategory = null, isAvailable = false, actionLabel = "Tout supprimer",eventLabel = "2::5"),
                                   item2,
                                   item5)
        // When
        val processedItems = processList(cart, universes, context, null, null, ITM)
        // Then
        Truth.assertThat(processedItems.toTypedArray() contentEquals expectedItems.toTypedArray()).isEqualTo(true)
    }

    @Test
    fun should_process_substitution() {
        // Given
        val substitution = UiSubstitution.UiSubstitutionLegacy(true, 2, true)
        val expectedItems = listOf(substitution)
        val cart = UiCart(price = "1.0",
                          itemCount = "12",
                          items = emptyList(),
                          uiSubstitution =UiSubstitution.UiSubstitutionLegacy(true, 2, true))
        // When
        val processedItems = processList(cart, emptyList(), context, null, null, ITM)
        // Then
        Truth.assertThat(processedItems).isEqualTo(expectedItems)
    }

    @Test
    fun should_not_process_substitution() {
        // Given
        val expectedItems = emptyList<MixedDelegate.Item>()
        val cart = UiCart(price = "1.0",
                          itemCount = "12",
                          items = emptyList(),
                          uiSubstitution = null)
        // When
        val processedItems = processList(cart, emptyList(), context, null, null, ITM)
        // Then
        Truth.assertThat(processedItems).isEqualTo(expectedItems)
    }

    private fun createUiItem(id: String,
                             universeId: Int,
                             isAvailable: Boolean) = UiCartItem(Item(data.domain.product.copy(universeId = universeId),
                                                                     2,
                                                                     true,
                                                                     true),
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
                                                                importantPicto = null,
                                                                productOrigin = null,
                                                                marketPlaceDelivery = null,
                                                                marketPlaceSeller = null
    )


}
