package com.intermarche.moninter.uitests.utils

import android.view.View
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import org.hamcrest.Description
import org.hamcrest.Matcher
import org.hamcrest.TypeSafeMatcher

class MatcherWithIndex(private val matcher: Matcher<View>, private val index: Int) :
    TypeSafeMatcher<View>() {
    private var currentIndex = -1
    private val isDisplayedMatcher = isDisplayed()

    override fun describeTo(description: Description) {
        description.appendText("with index: ")
        description.appendValue(index)
        matcher.describeTo(description)
    }

    override fun matchesSafely(view: View): Boolean {
        val match = matcher.matches(view) && isDisplayedMatcher.matches(view)
        if (match) {
            currentIndex++
        }
        return match && currentIndex == index
    }
}
