package com.intermarche.moninter.uitests

import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyAuthenticationActivity
import com.intermarche.moninter.uitests.utils.BaseTest
import com.intermarche.moninter.uitests.utils.FID_ID
import com.intermarche.moninter.uitests.utils.logout
import com.intermarche.moninter.uitests.utils.waitUntilActivityVisible
import com.schibsted.spain.barista.assertion.BaristaVisibilityAssertions.assertDisplayed
import com.schibsted.spain.barista.interaction.BaristaClickInteractions.clickOn
import org.junit.Test

class `10_Loyalty`: BaseTest() {
    init {
        startConnected = true
    }

    @Test
    fun checkFidNumber() {
        clickOn(R.string.nav_bar_loyalty)
        waitUntilActivityVisible<LoyaltyActivity>()
        takeScreenshot("LoyaltyConnected")

        assertDisplayed(FID_ID)
    }

    @Test
    fun notConnected() {
        logout()

        clickOn(R.string.nav_bar_loyalty)
        waitUntilActivityVisible<LoyaltyActivity>()
        takeScreenshot("LoyaltyNotConnected")


        clickOn(R.string.loyalty_form_create_cta)
        waitUntilActivityVisible<LoyaltyAuthenticationActivity>(mandatory = true)
        takeScreenshot("LoyaltyShouldConnect")
    }
}
