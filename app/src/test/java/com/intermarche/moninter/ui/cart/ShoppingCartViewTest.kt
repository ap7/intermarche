package com.intermarche.moninter.ui.cart

import com.intermarche.moninter.ui.cart.view.EmptyCartView
import com.intermarche.moninter.ui.cart.view.FilledCartView
import com.intermarche.moninter.ui.cart.view.NoEcommerceCartView
import com.intermarche.moninter.ui.cart.view.ShoppingCartView
import com.intermarche.moninter.ui.shared.views.FooterCartView
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.then
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner


@RunWith(MockitoJUnitRunner::class)
class ShoppingCartViewTest {

    @Mock private lateinit var filledView: FilledCartView
    @Mock private lateinit var emptyView: EmptyCartView
    @Mock private lateinit var noEcommerceView: NoEcommerceCartView
    @Mock private lateinit var footerView: FooterCartView

    private lateinit var cartView: ShoppingCartView

    @Before
    fun before() {
        cartView = ShoppingCartView(filledView, emptyView, noEcommerceView, footerView, {})
    }

    @Test
    fun should_display_empty_view() {
        // When
        cartView.setData(UiCart("0 €",
                                "0",
                                listOf(),
                                UiSubstitution.UiSubstitutionLegacy(true, 2)),
                         emptyList(),
                         true,
                         null,
                         null,
                         "0")

        // Then
        then(emptyView).should(once()).show()
        then(emptyView).should(never()).hide()
        then(noEcommerceView).should(never()).show()
        then(noEcommerceView).should(once()).hide()
        then(filledView).should(never()).show()
        then(filledView).should(once()).hide()
        then(footerView).should(never()).show()
        then(footerView).should(once()).hide()
    }

    @Test
    fun should_display_no_ecommerce_view() {
        // When

        cartView.setData(UiCart("0 €",
                                "0",
                                emptyList(),
                                UiSubstitution.UiSubstitutionLegacy(true, 2)),
                         emptyList(),
                         false,
                         null,
                         null,
                         "0")

        // Then
        then(noEcommerceView).should(never()).hide()
        then(noEcommerceView).should(once()).show()
        then(emptyView).should(never()).show()
        then(emptyView).should(once()).hide()
        then(filledView).should(never()).show()
        then(filledView).should(once()).hide()
        then(footerView).should(never()).show()
        then(footerView).should(once()).hide()
    }

    @Test
    fun should_display_filled_view() {
        // When
        cartView.setData(UiCart("3,14 €",
                                "1 produit",
                                listOf(mock()),
                                UiSubstitution.UiSubstitutionLegacy(true, 2)),
                         emptyList(),
                         true,
                         null,
                         null,
                         "3.14")

        // Then
        then(filledView).should(once()).show()
        then(filledView).should(never()).hide()
        then(footerView).should(once()).show()
        then(footerView).should(never()).hide()
        then(emptyView).should(never()).show()
        then(emptyView).should(once()).hide()
        then(noEcommerceView).should(never()).show()
        then(noEcommerceView).should(once()).hide()
    }
}
