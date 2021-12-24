package com.intermarche.moninter.uitests

import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.withText
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.galleries.GalleriesActivity
import com.intermarche.moninter.ui.product.families.view.ProductFamiliesActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.uitests.utils.BaseTest
import com.intermarche.moninter.uitests.utils.StringContainsIgnoreCase
import com.intermarche.moninter.uitests.utils.clickFixedListItem
import com.intermarche.moninter.uitests.utils.waitForRecyclerViewNotEmpty
import com.intermarche.moninter.uitests.utils.waitForViewDisplayed
import com.intermarche.moninter.uitests.utils.waitUntilActivityVisible
import com.schibsted.spain.barista.assertion.BaristaListAssertions.assertCustomAssertionAtPosition
import com.schibsted.spain.barista.assertion.BaristaListAssertions.assertDisplayedAtPosition
import com.schibsted.spain.barista.interaction.BaristaClickInteractions.clickOn
import com.schibsted.spain.barista.interaction.BaristaListInteractions.clickListItem
import com.schibsted.spain.barista.interaction.BaristaScrollInteractions.scrollTo
import org.hamcrest.Matchers.anyOf
import org.junit.Test

class `07_Promotions` : BaseTest() {

    @Test
    fun openPromotions() {
        clickOn(R.string.nav_bar_shelves)

        waitUntilActivityVisible<ProductUniversesActivity>()
        takeScreenshot("ProductUniversesActivity")

        waitForRecyclerViewNotEmpty(R.id.universe_list)

        assertDisplayedAtPosition(
            R.id.universe_list, 0,
            R.id.universe_name, R.string.home_shop_promotions
        )
        clickListItem(R.id.universe_list, 0)

        checkPromotionsNavigation()
    }

    @Test
    fun openPromotionsFromHome() {
        scrollTo(R.id.products_categories)
        takeScreenshot("HomeScrolledToUniverses")
        clickFixedListItem(R.id.list_univers, 0)

        checkPromotionsNavigation()
    }

    private fun checkPromotionsNavigation() {
        waitUntilActivityVisible<GalleriesActivity>()
        takeScreenshot("GalleriesActivity")

        clickListItem(R.id.gallerie_list, 0)

        waitUntilActivityVisible<ProductFamiliesActivity>(mandatory = true)
        takeScreenshot("ProductFamiliesActivity")

        waitForViewDisplayed(R.id.families_app_bar)
        takeScreenshot("ProductFamiliesActivity")

        assertCustomAssertionAtPosition(
            R.id.product_list_recyclerview, 0, R.id.benefit_right,
            matches(
                anyOf(
                    withText(StringContainsIgnoreCase("En ce moment !")),
                    withText(StringContainsIgnoreCase("en avantage")),
                    withText(StringContainsIgnoreCase("de remise")),
                    withText(StringContainsIgnoreCase("sur le 2ème")),
                    withText(StringContainsIgnoreCase("sur le 3ème"))
                )
            )
        )
    }
}
