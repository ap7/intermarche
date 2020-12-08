package com.intermarche.moninter.uitests

import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.uitests.utils.*
import com.schibsted.spain.barista.assertion.BaristaAssertions.assertAny
import com.schibsted.spain.barista.assertion.BaristaListAssertions.assertListNotEmpty
import com.schibsted.spain.barista.assertion.BaristaVisibilityAssertions.assertDisplayed
import com.schibsted.spain.barista.assertion.BaristaVisibilityAssertions.assertNotDisplayed
import com.schibsted.spain.barista.interaction.BaristaClickInteractions.clickOn
import com.schibsted.spain.barista.interaction.BaristaListInteractions.clickListItem
import org.junit.Test

class `09_SearchFilterSort`: BaseTest() {
    private val searchQuery = "chocolat"

    @Test
    fun findProduct() {
        goToSearch()

        writeToSearchView(R.id.search_toolbar_searchview, searchQuery, pressIme = true)

        waitForRecyclerViewNotEmpty(R.id.search_recyclerview)
        takeScreenshot("searchResultsDisplayed")
    }

    @Test
    fun findProductWithSuggestions() {
        goToSearch()

        writeToSearchView(R.id.search_toolbar_searchview, searchQuery)

        waitForViewDisplayed(R.id.search_completion_layout)
        waitForRecyclerViewNotEmpty(R.id.search_completion_layout)
        takeScreenshot("suggestionsDisplayed")

        clickListItem(R.id.search_completion_layout, 0)

        waitForRecyclerViewNotEmpty(R.id.search_recyclerview)
        takeScreenshot("searchResultsDisplayed")
    }

    @Test
    fun findProductNoResults() {
        goToSearch()

        writeToSearchView(R.id.search_toolbar_searchview, "abcdefgh", pressIme = true)

        waitForViewDisplayed(R.id.search_emptyview)
        takeScreenshot("emptyViewDisplayed")

        assertDisplayed(R.id.search_emptyview)
    }


    @Test
    fun sortBy() {
        findProduct()

        clickOn(R.id.product_list_header_sort)
        takeScreenshot("ShowSortPanel")
        clickOn(R.string.search_sort_price_asc)
        waitForViewHidden(R.id.search_progressbar)

        takeScreenshot("SortedByPriceAsc")
        assertListNotEmpty(R.id.search_recyclerview)


        clickOn(R.id.product_list_header_sort)
        clickOn(R.string.search_sort_price_desc)
        waitForViewHidden(R.id.search_progressbar)
        assertListNotEmpty(R.id.search_recyclerview)
        takeScreenshot("SortedByPriceDesc")

        clickOn(R.id.product_list_header_sort)
        clickOn(R.string.search_sort_price_cap_asc)
        waitForViewHidden(R.id.search_progressbar)
        assertListNotEmpty(R.id.search_recyclerview)
        takeScreenshot("SortedByPriceCapAsc")

        clickOn(R.id.product_list_header_sort)
        clickOn(R.string.search_sort_price_cap_desc)
        waitForViewHidden(R.id.search_progressbar)
        assertListNotEmpty(R.id.search_recyclerview)
        takeScreenshot("SortedByPriceCapDesc")


        // TODO : espresso - recup des valeurs.
    }

    @Test
    fun applyFilters() {
        findProduct()

        clickOn(R.id.product_list_header_filter_label)
        waitForRecyclerViewNotEmpty(R.id.search_filter_list)
        takeScreenshot("FilterPanel")

        clickOn(R.string.search_filter_group_universes)

        waitForRecyclerViewNotEmpty(R.id.search_filter_list)
        takeScreenshot("FilterPanelUnivers")
        clickListItem(R.id.search_filter_list, 0)

        clickOn(R.id.search_filter_submit)

        waitForViewHidden(R.id.search_progressbar)
        takeScreenshot("FilteredFamily")

        assertListNotEmpty(R.id.search_recyclerview)

        assertDisplayed(R.id.product_list_header_filter_count, "1")


        //
        clickOn(R.id.product_list_header_filter_label)
        waitForRecyclerViewNotEmpty(R.id.search_filter_list)
        clickOn(R.string.search_filter_group_brands)

        waitForRecyclerViewNotEmpty(R.id.search_filter_list)
        takeScreenshot("FilterPanelBrand")
        clickListItem(R.id.search_filter_list, 0)

        clickOn(R.id.search_filter_submit)

        waitForViewHidden(R.id.search_progressbar)
        takeScreenshot("FilteredFamilyAndBrand")
        assertListNotEmpty(R.id.search_recyclerview)

        // TODO : Bug ?
        //assertDisplayed(R.id.product_list_header_filter_count, "2")

        clickOn(R.id.product_list_header_filter_label)
        clickOn(R.string.search_filter_deselect_all)
        waitForViewHidden(R.id.search_progressbar)
        takeScreenshot("FilterCleared")
        assertListNotEmpty(R.id.search_recyclerview)
        assertNotDisplayed(R.id.product_list_header_filter_count)
    }

    private fun goToSearch() {
        clickOn(R.string.nav_bar_shelves)
        waitUntilActivityVisible<ProductUniversesActivity>()
        takeScreenshot("ProductUniversesActivity")
        clickOn(R.id.toolbar_search)

        waitUntilActivityVisible<SearchActivity>()
        takeScreenshot("SearchActivity")

        assertAny<View>(R.id.search_toolbar_searchview) { it.hasFocus() }
    }
}
