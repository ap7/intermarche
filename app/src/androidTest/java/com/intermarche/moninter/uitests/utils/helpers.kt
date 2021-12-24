package com.intermarche.moninter.uitests.utils

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.view.View
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.NoMatchingViewException
import androidx.test.espresso.action.ViewActions
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.pressImeActionButton
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.supportsInputMethods
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.platform.app.InstrumentationRegistry
import com.intermarche.moninter.R
import com.schibsted.spain.barista.interaction.BaristaClickInteractions.clickOn
import com.schibsted.spain.barista.internal.util.resourceMatcher
import org.hamcrest.CoreMatchers.allOf
import org.hamcrest.Matcher
import org.hamcrest.core.AllOf
import org.hamcrest.core.IsNot.not

fun waitForRecyclerViewNotEmpty(id: Int) {
    onView(withId(id)).perform(WaitAction.waitFor(RecyclerViewIsNotEmpty()))
}

fun waitForViewDisplayed(id: Int) {
    onView(withId(id)).perform(WaitAction.waitFor(isDisplayed()))
}

fun waitForViewHidden(id: Int) {
    onView(withId(id)).perform(WaitAction.waitFor(not(isDisplayed())))
}

inline fun <reified T : Activity> waitUntilActivityVisible(
    timeout: Long = 10,
    mandatory: Boolean = false
): Boolean {

    val CONDITION_CHECK_INTERVAL = 100L

    val isVisible = {
        val am =
            InstrumentationRegistry.getInstrumentation().targetContext.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val visibleActivityName = am.appTasks[0].taskInfo.topActivity?.className
        visibleActivityName == T::class.java.name
    }

    val startTime = System.currentTimeMillis()
    while (!isVisible()) {
        Thread.sleep(CONDITION_CHECK_INTERVAL)
        if (System.currentTimeMillis() - startTime >= timeout * 1000) {
            if (mandatory) {
                throw AssertionError("Activity ${T::class.java.simpleName} not visible after $timeout seconds")
            } else {
                println("Activity ${T::class.java.simpleName} timed out but it's OK!")
                return false
            }
        }
    }
    return true
}

fun writeToSearchView(id: Int, text: String, pressIme: Boolean = false) {
    // Access the true input view of the SearchView.
    val view = onView(AllOf.allOf(supportsInputMethods(), isDescendantOfA(withId(id))))
    if (pressIme) {
        view.perform(typeText(text), pressImeActionButton())
    } else {
        view.perform(typeText(text))
    }
}

/**
 * Return true if a view with the specified viewId contains the text with the specified
 * textId. Otherwise, return false, without exceptions.
 */
fun checkDisplayed(viewId: Int, textId: Int): Boolean {
    return try {
        onView(allOf(withId(viewId), withText(textId))).check(matches(isDisplayed()))
        true
    } catch (e: NoMatchingViewException) {
        false
    }
}

/**
 * Click on the view with specified id, or contening the specified string resource.
 * If view was't there fail silently end return false.
 */
fun tryClick(id: Int): Boolean {
    return try {
        clickOn(id)
        true
    } catch (e: Exception) {
        false
    }
}

/**
 * Click on the [index]'th view with the specified view or string [resId]
 */
fun clickOn(resId: Int, index: Int) {
    onView(MatcherWithIndex(resId.resourceMatcher(), index))
        .perform(click())
}

/**
 * Click on the [index]'th view with the specified [text]
 */
fun clickOn(text: String, index: Int) {
    onView(MatcherWithIndex(withText(text), index))
        .perform(click())
}

/**
 * Assert any matcher on the [index]'th view with specified [viewId]
 */
fun assertAny(viewId: Int, index: Int, matcher: Matcher<View>) {
    onView(MatcherWithIndex(withId(viewId), index))
        .check(matches(matcher))
}

fun clickFixedListItem(linearLayoutId: Int, position: Int) {
    onView(atPositionOnFixedList(linearLayoutId, position))
        .perform(ViewActions.click())
}

fun assertDisplayedFixedListItem(linearLayoutId: Int, position: Int, itemViewId: Int, textId: Int) {
    onView(atPositionOnFixedList(linearLayoutId, position, itemViewId))
        .check(matches(withText(textId)))
}

fun assertFixedListNotEmpty(linearLayoutId: Int) {
    onView(atPositionOnFixedList(R.id.prospectus_list, 0))
        .check(matches(isDisplayed()))
}

fun getLauncherPackageName(): String {
    // Create launcher Intent
    val intent = Intent(Intent.ACTION_MAIN)
    intent.addCategory(Intent.CATEGORY_HOME)

    // Use PackageManager to get the launcher package name
    val pm = ApplicationProvider.getApplicationContext<Context>().packageManager
    val resolveInfo = pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
    return resolveInfo?.activityInfo?.packageName ?: ""
}
