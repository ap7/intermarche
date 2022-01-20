package com.intermarche.moninter.core

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.mock
import java.util.Locale
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers
import org.mockito.Mockito.verify

class ShoppingCartExtensionsTest {

    private lateinit var shoppingCart: ShoppingCart
    private lateinit var product: Product

    @Before
    fun before() {
        shoppingCart = mock()
        product = Data().domain.product.copy(idProduit = "3571492480009")
    }

    @Test
    fun should_add_product() {
        // Given
        val quantity = 3

        // When
        shoppingCart.addProductIntoCart(product, quantity, true, null, offerId = null)

        // Then
        verify(shoppingCart).addProductIntoCart(
            eq(product),
            eq(quantity),
            eq(true),
            ArgumentMatchers.isNull(),
            ArgumentMatchers.isNull()
        )
    }

    @Test
    fun should_format_quantity_for_pu() {
        // given
        val product = product.copy(type = Product.ProductType.PU)

        // then
        Truth.assertThat(product.formatQuantity(5, Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_for_puv() {
        // given
        val product = product.copy(type = Product.ProductType.PUV)
        // then
        Truth.assertThat(product.formatQuantity(5, Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_for_pup() {
        // given
        val product = product.copy(type = Product.ProductType.PUP)
        // then
        Truth.assertThat(product.formatQuantity(5, Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_for_ppv() {
        // given
        val product = product.copy(type = Product.ProductType.PPV)
        // then
        Truth.assertThat(product.formatQuantity(5, Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_for_pvi_when_quantity_greater_than_ratio() {
        // given
        val product = product.copy(
            type = Product.ProductType.PVI,
            firstQuantityIncrement = 500,
            quantityIncrement = 250
        )
        val quantity = 1500
        // then
        Truth.assertThat(product.formatQuantity(quantity, Locale.FRANCE)).isEqualTo("1,5 kg")
    }

    @Test
    fun should_format_quantity_for_pvi_when_quantity_less_than_ratio() {
        // given
        val product = product.copy(
            type = Product.ProductType.PVI,
            firstQuantityIncrement = 500,
            quantityIncrement = 250
        )
        val quantity = 500
        // then
        Truth.assertThat(product.formatQuantity(quantity, Locale.FRANCE)).isEqualTo("500 g")
    }

    @Test
    fun should_format_quantity_for_pvi_when_quantity_equals_ratio() {
        // given
        val product = product.copy(
            type = Product.ProductType.PVI,
            firstQuantityIncrement = 500,
            quantityIncrement = 250
        )
        val quantity = 1000
        // then
        Truth.assertThat(product.formatQuantity(quantity, Locale.FRANCE)).isEqualTo("1 kg")
    }

    @Test
    fun should_format_quantity_label_for_pu() {
        // given
        val item = Item(
            product = product.copy(type = Product.ProductType.PU),
            quantityIncrementCount = 5,
            acceptsSubstitution = product.isSubstitutable,
            isSynced = true
        )
        // then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_label_for_puv() {
        // given
        val item = Item(
            product.copy(type = Product.ProductType.PUV),
            quantityIncrementCount = 5,
            acceptsSubstitution = product.isSubstitutable,
            isSynced = true
        )
        // then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_label_for_pup() {
        // given
        val item = Item(
            product.copy(type = Product.ProductType.PUP),
            quantityIncrementCount = 5,
            acceptsSubstitution = product.isSubstitutable,
            isSynced = true
        )
        // then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_label_for_ppv() {
        // given
        val item = Item(
            product.copy(type = Product.ProductType.PPV),
            quantityIncrementCount = 5,
            acceptsSubstitution = product.isSubstitutable,
            isSynced = true
        )
        // then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("5")
    }

    @Test
    fun should_format_quantity_label_pvi_when_quantity_greater_than_ratio() {
        // given
        val item = Item(
            product.copy(
                type = Product.ProductType.PVI,
                firstQuantityIncrement = 500,
                quantityIncrement = 250,
                isSubstitutable = false
            ),
            quantityIncrementCount = 5,
            acceptsSubstitution = false,
            isSynced = true
        )
        // then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("1,5 kg")
    }

    @Test
    fun should_format_quantity_label_pvi_when_quantity_less_than_ratio() {
        // given
        val item = Item(
            product.copy(
                type = Product.ProductType.PVI,
                firstQuantityIncrement = 500,
                quantityIncrement = 250,
                isSubstitutable = false
            ),
            quantityIncrementCount = 1,
            acceptsSubstitution = false,
            isSynced = true
        )
        // then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("500 g")
    }

    @Test
    fun should_format_quantity_label_pvi_when_quantity_equals_ratio() {
        // given
        val item = Item(
            product.copy(
                type = Product.ProductType.PVI,
                firstQuantityIncrement = 500,
                quantityIncrement = 250,
                isSubstitutable = false
            ),
            quantityIncrementCount = 3,
            acceptsSubstitution = false,
            isSynced = true
        )
        // then
        Truth.assertThat(item.getQuantityLabel(Locale.FRANCE)).isEqualTo("1 kg")
    }
    @Test
    fun should_get_weight_equivalent_only_for_pvi() {
        val productPUP = Data.Domain().product.copy(
            weightUnit = 150, libelleGrammage = "figues",
            type = Product.ProductType.PUP
        )
        Truth.assertThat(productPUP.getUnitsPerWeight(1)).isNull()
        val productPPV = Data.Domain().product.copy(
            weightUnit = 150, libelleGrammage = "figues",
            type = Product.ProductType.PPV
        )
        Truth.assertThat(productPPV.getUnitsPerWeight(1)).isNull()
        val productPU = Data.Domain().product.copy(
            weightUnit = 150, libelleGrammage = "figues",
            type = Product.ProductType.PU
        )
        Truth.assertThat(productPU.getUnitsPerWeight(1)).isNull()

        val productPUV = Data.Domain().product.copy(
            weightUnit = 150,
            libelleGrammage = "figues",
            type = Product.ProductType.PUV
        )
        Truth.assertThat(productPUV.getUnitsPerWeight(1)).isNull()

        val productPVI = Data.Domain().product.copy(
            weightUnit = 150,
            libelleGrammage = "figues",
            type = Product.ProductType.PVI
        )
        Truth.assertThat(productPVI.getUnitsPerWeight(300)).isEqualTo("2 figues")
    }
}
