package com.intermarche.moninter.uitests

import android.view.View
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.ui.product.families.view.ProductFamiliesActivity
import com.intermarche.moninter.ui.product.shelves.view.ProductShelvesActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.uitests.utils.BaseTest
import com.intermarche.moninter.uitests.utils.StringContainsIgnoreCase
import com.intermarche.moninter.uitests.utils.assertAny
import com.intermarche.moninter.uitests.utils.waitForRecyclerViewNotEmpty
import com.intermarche.moninter.uitests.utils.waitUntilActivityVisible
import com.intermarche.moninter.uitests.utils.writeToSearchView
import com.schibsted.spain.barista.assertion.BaristaAssertions.assertAny
import com.schibsted.spain.barista.interaction.BaristaClickInteractions.clickOn
import com.schibsted.spain.barista.interaction.BaristaScrollInteractions.scrollTo
import org.junit.Test

class `04_FindProduct` : BaseTest() {

    private val searchQuery = "chocolat"

    @Test
    fun findProductFromHomeContainer() {
        clickOn(R.id.search_container)

        waitUntilActivityVisible<SearchActivity>()
        takeScreenshot("SearchActivity")

        assertAny<View>(R.id.search_toolbar_searchview) { it.hasFocus() }

        searchPressIME()
    }

    @Test
    fun findProductFromHomeHeader() {
        scrollTo(R.id.list_univers)

        clickOn(R.id.toolbar_search)

        waitUntilActivityVisible<SearchActivity>()
        takeScreenshot("SearchActivity")

        assertAny<View>(R.id.search_toolbar_searchview) { it.hasFocus() }

        searchPressIME()
    }

    @Test
    fun findProductFromShelves() {
        clickOn(R.string.nav_bar_shelves)
        waitUntilActivityVisible<ProductUniversesActivity>()
        takeScreenshot("ProductUniversesActivity")
        clickOn(R.id.toolbar_search)

        waitUntilActivityVisible<SearchActivity>()
        takeScreenshot("SearchActivity")

        assertAny<View>(R.id.search_toolbar_searchview) { it.hasFocus() }

        searchPressIME()
    }

    @Test
    fun findProductFromMyProducts() {
        clickOn(R.string.nav_bar_my_products)
        waitUntilActivityVisible<FavouriteActivity>()
        takeScreenshot("FavouriteActivity")
        clickOn(R.id.toolbar_search)

        waitUntilActivityVisible<SearchActivity>()
        takeScreenshot("SearchActivity")

        assertAny<View>(R.id.search_toolbar_searchview) { it.hasFocus() }

        searchPressIME()
    }

    @Test
    fun navigateShelves() {
        clickOn(R.string.nav_bar_shelves)
        waitUntilActivityVisible<ProductUniversesActivity>()
        takeScreenshot("ProductUniversesActivity")

        clickOn("Fruits & Légumes")
        waitUntilActivityVisible<ProductShelvesActivity>()
        takeScreenshot("ProductShelvesActivity")

        clickOn("Fruits & légumes BIO")
        waitUntilActivityVisible<ProductFamiliesActivity>()
        takeScreenshot("ProductFamiliesActivity")

        // TODO AmbiguousViewMatcherException
//        waitForViewHidden(R.id.product_list_progressbar)
        takeScreenshot("ProductsDisplayed")
    }

    private fun searchPressIME() {
        writeToSearchView(R.id.search_toolbar_searchview, searchQuery, pressIme = true)

        assertValidSearchResults()
    }

    private fun assertValidSearchResults() {

        waitForRecyclerViewNotEmpty(R.id.search_recyclerview)
        takeScreenshot("searchResultsDisplayed")

        onView(withId(R.id.search_terms)).check(
            matches(
                withText(
                    StringContainsIgnoreCase(
                        searchQuery
                    )
                )
            )
        )

        assertAny(
            R.id.search_result_cell_description, 0,
            withText(StringContainsIgnoreCase(searchQuery))
        )
    }
}
