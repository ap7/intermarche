package com.intermarche.moninter.ui.checkout

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.checkout.ShoppingCartSummary
import com.intermarche.moninter.system.AndroidResources
import java.util.Locale
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ShoppingCartSummaryTest {

    private lateinit var androidResources: AndroidResources
    private lateinit var locale: Locale

    @Before
    fun before() {
        androidResources = AndroidResources(RuntimeEnvironment.application)
        locale = Locale.FRANCE
    }

    @Test
    fun should_format_multiple_items_count_to_label() {
        Truth.assertThat(ShoppingCartSummary(2.2, 3).toItemCountLabel(androidResources))
            .isEqualTo("3 produits")
    }

    @Test
    fun should_format_single_item_count_to_label() {
        Truth.assertThat(ShoppingCartSummary(2.2, 1).toItemCountLabel(androidResources))
            .isEqualTo("1 produit")
    }

    @Test
    fun should_format_single_item_count_to_label_0() {
        Truth.assertThat(ShoppingCartSummary(2.2, 0).toItemCountLabel(androidResources))
            .isEqualTo("0 produit")
    }

    @Test
    fun should_format_amount_to_label() {
        Truth.assertThat(ShoppingCartSummary(2.2, 1).toPriceLabel(locale)).isEqualTo("2,20 €")
    }

    @Test
    fun should_format_0_amount_to_label() {
        Truth.assertThat(ShoppingCartSummary(0.0, 1).toPriceLabel(locale)).isEqualTo("0,00 €")
    }

    @Test
    fun should_format_shopping_cart_summary_to_cart_ui_model() {
        val shoppingCartSummary = ShoppingCartSummary(24.2, 12)
        val expected = UiCartFooter("24,20 €", "12 produits")
        Truth.assertThat(shoppingCartSummary.toUiShoppingCartSummary(androidResources, locale))
            .isEqualTo(expected)
    }
}
