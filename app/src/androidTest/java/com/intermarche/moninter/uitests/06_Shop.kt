package com.intermarche.moninter.uitests

import android.view.View
import com.CritizrSDK.CritizrActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.store.details.StoreDetailActivity
import com.intermarche.moninter.ui.store.delivery.TimeSlotsActivity
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.uitests.utils.*
import com.schibsted.spain.barista.assertion.BaristaAssertions.assertAny
import com.schibsted.spain.barista.interaction.BaristaClickInteractions.clickOn
import com.schibsted.spain.barista.interaction.BaristaScrollInteractions.scrollTo
import org.junit.Test

class `06_Shop`: BaseTest() {

    @Test
    fun openShopScreen() {
        waitForViewDisplayed(R.id.home_store_layout)
        takeScreenshot("HomeStorePopulated")

        clickOn(R.id.home_store_layout)
        waitUntilActivityVisible<StoreDetailActivity>()
        takeScreenshot("StoreDetailActivity")
    }

    @Test
    fun nextDriveSlot() {
        openShopScreen()

        assertDisplayedFixedListItem(R.id.store_services, 0,
                R.id.store_access_mode_cell_title,
                R.string.delivery_access_mode_drive)

        clickFixedListItem(R.id.store_services, 0)

        waitUntilActivityVisible<TimeSlotsActivity>()
        takeScreenshot("StoreDetailActivity")

        assertAny<View>(R.string.delivery_access_mode_drive) { it.isSelected }
    }

    @Test
    fun nextDeliverySlot() {
        openShopScreen()

        assertDisplayedFixedListItem(R.id.store_services, 1,
                R.id.store_access_mode_cell_title, R.string.delivery_access_mode_shipping)
        clickFixedListItem(R.id.store_services, 1)

        waitUntilActivityVisible<TimeSlotsActivity>()
        takeScreenshot("StoreDetailActivity")

        assertAny<View>(R.string.delivery_access_mode_shipping) { it.isSelected }
    }

    @Test
    fun startOpinion() {
        openShopScreen()

        clickOn(R.id.store_feedback)
        waitUntilActivityVisible<CritizrActivity>()
        takeScreenshot("CritizrActivity")
    }

    @Test
    fun openShops() {
        scrollTo(R.id.home_shop_list_container)
        takeScreenshot("HomeShopTitle")
        clickFixedListItem(R.id.home_shop_list, 0)

        waitUntilActivityVisible<ShopActivity>(mandatory = true)
        takeScreenshot("ShopActivity")
    }
}
