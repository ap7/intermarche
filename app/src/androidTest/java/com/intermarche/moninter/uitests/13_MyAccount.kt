package com.intermarche.moninter.uitests

import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.AccountHelpActivity
import com.intermarche.moninter.ui.account.management.discount.AccountDiscountsActivityLegacy
import com.intermarche.moninter.ui.account.management.preferences.NotificationsActivity
import com.intermarche.moninter.ui.account.ordersList.AccountOrdersListWithMarketPlaceActivity
import com.intermarche.moninter.uitests.utils.BaseTest
import com.intermarche.moninter.uitests.utils.waitUntilActivityVisible
import com.schibsted.spain.barista.assertion.BaristaVisibilityAssertions.assertDisplayed
import com.schibsted.spain.barista.interaction.BaristaClickInteractions.clickOn
import org.junit.Test

class `13_MyAccount` : BaseTest() {
    init {
        startConnected = true
    }

    @Test
    fun checkOrders() {
        goToConnectedAccount()
        clickOn(R.id.account_item_orders)

        waitUntilActivityVisible<AccountOrdersListWithMarketPlaceActivity>()
        takeScreenshot("AccountOrdersListWithMarketPlaceActivity")

        assertDisplayed(R.string.orders_list_intermarcher)
        assertDisplayed(R.string.orders_list_marketPlace)

        clickOn(R.string.orders_list_marketPlace)

        assertDisplayed(R.string.goto_partners_orders_cta)
    }

    @Test
    fun checkDiscount() {
        goToConnectedAccount()
        clickOn(R.id.account_item_discount_codes)

        waitUntilActivityVisible<AccountDiscountsActivityLegacy>()
        takeScreenshot("AccountDiscountsActivity")

        assertDisplayed(R.string.account_discount_coupons)
        assertDisplayed(R.string.account_discount_discounts)

        // TODO : what to check on these fragemnt ?
//        clickOn(R.string.account_discount_coupons)
//        clickOn(R.string.account_discount_discounts)
    }

    @Test
    fun checkPreferences() {
        goToConnectedAccount()
        clickOn(R.id.account_item_preferences)

        waitUntilActivityVisible<NotificationsActivity>()
        takeScreenshot("NotificationsActivity")

        assertDisplayed(R.string.preferences_form_offers_title)
    }

    @Test
    fun checkHelp() {
        goToConnectedAccount()
        clickOn(R.id.account_item_help)

        waitUntilActivityVisible<AccountHelpActivity>()
        takeScreenshot("AccountHelpActivity")

        assertDisplayed(R.string.account_help_need_help)
    }

    private fun goToConnectedAccount() {
        clickOn(R.string.nav_bar_account)
        waitUntilActivityVisible<AccountActivity>()
        takeScreenshot("AccountActivity")
    }
}
