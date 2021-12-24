package com.intermarche.moninter.uitests

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.matcher.ViewMatchers
import androidx.test.espresso.matcher.ViewMatchers.withContentDescription
import androidx.test.espresso.matcher.ViewMatchers.withId
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.uitests.utils.BaseTest
import com.intermarche.moninter.uitests.utils.choosePdv
import com.intermarche.moninter.uitests.utils.waitUntilActivityVisible
import com.schibsted.spain.barista.assertion.BaristaVisibilityAssertions.assertDisplayed
import org.hamcrest.Matchers.allOf
import org.junit.Test

class `03_StoreLocator` : BaseTest() {

    @Test
    fun storeLocator() {
        pickPdv("Lyon")
        pickPdv("Gauchy") // go back to gauchy

        waitUntilActivityVisible<HomeActivity>()
        assertDisplayed("Hyper Gauchy")
    }

    private fun pickPdv(pdvName: String) {
        onView(withContentDescription("Magasin")).perform(click())
        waitUntilActivityVisible<HomeActivity>()
        onView(withId(R.id.home_store_more)).perform(click())
        onView(
            allOf(
                withId(R.id.title),
                ViewMatchers.withText("Changer de magasin")
            )
        ).perform(click())
        choosePdv(pdvName)
    }
}
