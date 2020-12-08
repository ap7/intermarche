package com.intermarche.moninter.uitests

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.uitests.utils.BaseTest
import com.intermarche.moninter.uitests.utils.login
import com.intermarche.moninter.uitests.utils.waitUntilActivityVisible
import com.schibsted.spain.barista.interaction.BaristaClickInteractions.clickOn
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class `02_Login` : BaseTest() {
    init {
        startConnected = false
    }

    @Test
    fun loginTest() {
        clickOn(R.string.nav_bar_account)
        waitUntilActivityVisible<AccountActivity>()
        takeScreenshot("AccountActivity")

        login()
    }
}
