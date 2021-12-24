package com.intermarche.moninter.uitests

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.prospectus.view.ProspectusActivity
import com.schibsted.spain.barista.assertion.BaristaListAssertions.assertCustomAssertionAtPosition
import com.schibsted.spain.barista.assertion.BaristaListAssertions.assertListNotEmpty
import com.schibsted.spain.barista.interaction.BaristaClickInteractions.clickOn
import com.schibsted.spain.barista.interaction.BaristaListInteractions.clickListItem
import com.schibsted.spain.barista.interaction.BaristaListInteractions.clickListItemChild
import com.schibsted.spain.barista.interaction.BaristaScrollInteractions.scrollTo
import org.hamcrest.Matchers.not
import org.junit.Test

class `08_Prospectus` : BaseTest() {

    @Test
    fun openProspectus() {
        openProspectusActivity()

        waitForViewDisplayed(R.id.prospectus_pager)
        takeScreenshot("FirstPageLoaded")

        onView(withId(R.id.prospectus_pager)).check(matches(isDisplayed()))
    }

    @Test
    fun openProspectusGrid() {
        openProspectusActivity()

        clickOn(R.id.prospectus_grid)
        waitForRecyclerViewNotEmpty(R.id.prospectus_list)
        takeScreenshot("GridLoaded")

        assertListNotEmpty(R.id.prospectus_list)
    }

    @Test
    fun goToPagesFromGridClick() {
        openProspectusActivity()

        clickOn(R.id.prospectus_grid)
        waitForRecyclerViewNotEmpty(R.id.prospectus_list)
        takeScreenshot("GridLoaded")

        clickListItem(R.id.prospectus_list, 0)

        waitForViewDisplayed(R.id.prospectus_pager)
        takeScreenshot("PagerLoaded")
    }

    @Test
    fun openProspectusList() {
        openProspectusActivity()

        clickOn(R.id.prospectus_sort_list)
        waitForRecyclerViewNotEmpty(R.id.prospectus_list)
        takeScreenshot("ListLoaded")

        // Use item 1, as item 0 should be a family header !
        clickListItem(R.id.prospectus_list, 1)
        takeScreenshot("DetailsShowed")

        assertCustomAssertionAtPosition(
            R.id.prospectus_list, 1, R.id.prospectus_product_desc,
            matches(isDisplayed())
        )

        assertCustomAssertionAtPosition(
            R.id.prospectus_list, 1, R.id.prospectus_product_close_quickview,
            matches(isDisplayed())
        )
        clickListItemChild(R.id.prospectus_list, 1, R.id.prospectus_product_close_quickview)

        assertCustomAssertionAtPosition(
            R.id.prospectus_list, 1,
            R.id.prospectus_product_desc, matches(not(isDisplayed()))
        )
    }

    private fun openProspectusActivity() {
        scrollTo(R.id.home_prospectuses)

        clickFixedListItem(R.id.home_prospectuses_list, 0)

        waitUntilActivityVisible<ProspectusActivity>()
        takeScreenshot("ProspectusActivity")
    }
}
