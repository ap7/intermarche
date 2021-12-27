package com.intermarche.moninter.uitests

import com.intermarche.moninter.R
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsActivity
import com.intermarche.moninter.ui.checkout.orderrecap.OrderRecapActivity
import com.intermarche.moninter.ui.checkout.payment.PaymentActivity
import com.intermarche.moninter.ui.checkout.recap.OrderRecapActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.uitests.utils.BaseTest
import com.intermarche.moninter.uitests.utils.waitForRecyclerViewNotEmpty
import com.intermarche.moninter.uitests.utils.waitForViewDisplayed
import com.intermarche.moninter.uitests.utils.waitUntilActivityVisible
import com.intermarche.moninter.uitests.utils.writeToSearchView
import com.schibsted.spain.barista.assertion.BaristaVisibilityAssertions.assertDisplayed
import com.schibsted.spain.barista.interaction.BaristaClickInteractions.clickOn
import com.schibsted.spain.barista.interaction.BaristaDialogInteractions.clickDialogPositiveButton
import com.schibsted.spain.barista.interaction.BaristaListInteractions.clickListItemChild
import com.schibsted.spain.barista.interaction.BaristaMenuClickInteractions.clickMenu
import com.schibsted.spain.barista.interaction.BaristaScrollInteractions.scrollTo
import com.schibsted.spain.barista.interaction.BaristaSpinnerInteractions.clickSpinnerItem
import org.junit.Test

class `05_Checkout` : BaseTest() {
    init {
        startConnected = true
    }

    @Test
    fun prepareCart() {
        clickOn(R.id.search_container)
        waitUntilActivityVisible<SearchActivity>()
        takeScreenshot("SearchActivity")
        writeToSearchView(R.id.search_toolbar_searchview, "chocolat", pressIme = true)

        waitForRecyclerViewNotEmpty(R.id.search_recyclerview)
        takeScreenshot("searchResultsDisplayed")

        clickListItemChild(R.id.search_recyclerview, 0, R.id.search_result_cell_cart_button)
        clickListItemChild(R.id.search_recyclerview, 2, R.id.search_result_cell_cart_button)

        clickOn(R.id.toolbar_shopping_cart_summary)

        waitUntilActivityVisible<ShoppingCartActivity>()
        takeScreenshot("ShoppingCartActivity")

        assertDisplayed(R.id.footer_count_items, "2 produits")

//        clickOn(R.id.footer_button)

//        waitUntilActivityVisible<CheckoutAuthenticationActivity>()
//        takeScreenshot("CheckoutAuthenticationActivity")
//
//        assertDisplayed(R.string.account_register_title)
//
//        clickBack()
//        waitUntilActivityVisible<ShoppingCartActivity>()
//        takeScreenshot("ShoppingCartActivity")

        clickMenu(R.id.empty_shop_cart)

        clickDialogPositiveButton()

        waitForViewDisplayed(R.id.empty_action)
        assertDisplayed(R.id.empty_action)
    }

    @Test
    fun checkoutDrive() {
        clickOn(R.id.search_container)
        waitUntilActivityVisible<SearchActivity>()
        takeScreenshot("SearchActivity")
        writeToSearchView(R.id.search_toolbar_searchview, "chocolat", pressIme = true)

        waitForRecyclerViewNotEmpty(R.id.search_recyclerview)
        takeScreenshot("searchResultsDisplayed")

        clickListItemChild(R.id.search_recyclerview, 0, R.id.search_result_cell_cart_button)
        clickListItemChild(R.id.search_recyclerview, 2, R.id.search_result_cell_cart_button)

        clickOn(R.id.toolbar_shopping_cart_summary)

        waitUntilActivityVisible<ShoppingCartActivity>()
        takeScreenshot("ShoppingCartActivity")

        assertDisplayed(R.id.footer_count_items, "2 produits")

        clickOn(R.id.footer_button)
        waitUntilActivityVisible<DeliveryMethodsActivity>()
        takeScreenshot("DeliveryMethodsActivity")

        clickOn("11:00 - 12:00")

        // waitUntilActivityVisible<CheckoutRecapActivity>(mandatory = true)
        // takeScreenshot("CheckoutRecapActivity")

        clickOn(R.id.footer_button)

        waitUntilActivityVisible<PaymentActivity>(mandatory = true)
        takeScreenshot("PaymentActivity")

        clickOn(R.id.payment_tos_checkbox)
        scrollTo(R.id.payment_method_spinner)

        clickSpinnerItem(R.id.payment_method_spinner, 1)
        clickOn(R.id.footer_button)

        waitUntilActivityVisible<OrderRecapActivity>()
        takeScreenshot("OrderRecapActivity")
        assertDisplayed("Félicitations !")
    }
}
