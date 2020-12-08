package com.intermarche.moninter.uitests

import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.ordersListMarketPlace.AccountOrdersListWithMarketPlaceActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.order.OrderDetailActivity
import com.intermarche.moninter.uitests.utils.BaseTest
import com.intermarche.moninter.uitests.utils.waitForViewDisplayed
import com.intermarche.moninter.uitests.utils.waitUntilActivityVisible
import com.schibsted.spain.barista.assertion.BaristaVisibilityAssertions.assertDisplayed
import com.schibsted.spain.barista.interaction.BaristaClickInteractions.clickOn
import com.schibsted.spain.barista.interaction.BaristaDialogInteractions.clickDialogPositiveButton
import com.schibsted.spain.barista.interaction.BaristaMenuClickInteractions.clickMenu
import org.junit.Test

class `12_Reorder` : BaseTest() {
    init {
        startConnected = true
    }

    @Test
    fun reorderCanceledCommand() {
        clickOn(R.string.nav_bar_account)

        waitUntilActivityVisible<AccountActivity>()
        takeScreenshot("AccountActivity")
        clickOn(R.id.account_item_orders)

        waitUntilActivityVisible<AccountOrdersListWithMarketPlaceActivity>()
        takeScreenshot("AccountOrdersListWithMarketPlaceActivity")
        clickOn(R.string.order_status_canceled)

        waitUntilActivityVisible<OrderDetailActivity>()
        takeScreenshot("OrderDetailActiviry")

        clickOn(R.string.order_relaunch_order)


        takeScreenshot("PopupReorder")
        clickOn(R.string.order_relaunch_poduct_add_all)

        // check the cart, we expect to find what has been added in the checkout scenario.

        waitUntilActivityVisible<AccountOrdersListWithMarketPlaceActivity>()
        takeScreenshot("AccountOrdersListWithMarketPlaceActivity")
        clickOn(R.string.order_details_see_cart)
//
//        clickOn(R.string.nav_bar_shelves)
//        waitUntilActivityVisible<ProductUniversesActivity>()
//        takeScreenshot("ProductUniversesActivity")
//
//        clickOn(R.id.toolbar_shopping_cart_summary)

        waitUntilActivityVisible<ShoppingCartActivity>()
        takeScreenshot("ShoppingCartActivity")

        assertDisplayed(R.id.footer_count_items, "2 produits")

        clickMenu(R.id.empty_shop_cart)

        clickDialogPositiveButton()

        waitForViewDisplayed(R.id.empty_action)
        assertDisplayed(R.id.empty_action)
    }

}
