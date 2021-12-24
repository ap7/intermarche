package com.intermarche.moninter.uitests.utils

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.NoMatchingViewException
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.swipeUp
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.matcher.RootMatchers.isPlatformPopup
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObjectNotFoundException
import androidx.test.uiautomator.UiSelector
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.details.StoreDetailActivity
import com.schibsted.spain.barista.interaction.BaristaClickInteractions.clickBack
import com.schibsted.spain.barista.interaction.BaristaClickInteractions.clickOn
import com.schibsted.spain.barista.interaction.BaristaDialogInteractions.clickDialogPositiveButton
import com.schibsted.spain.barista.interaction.BaristaListInteractions.clickListItemChild
import com.schibsted.spain.barista.interaction.BaristaMenuClickInteractions.clickMenu

const val USER_MAIL = "espresso1_intermarche@yopmail.com"
const val PASSWORD = "@Mousquetaires1"

const val DEFAULT_STORE = "Gauchy"

const val FID_ID = "3250390280000343974"

/**
 * Call it from a not connected fragment, like AccountActivity
 */
fun login() {
    clickOn(R.id.sign_in_button)

//        try {
    loginItm()
    // Infinite loop if itmconnect down.
//        } catch (e: UiObjectNotFoundException) {
//            onView(withContentDescription("Compte")).perform(click())
//
//            waitUntilActivityVisible<AccountActivity>()
//
//            logout()
//            login()
//        }
}

@Throws(UiObjectNotFoundException::class)
private fun loginItm() {
    val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    Thread.sleep(5000) // wait webview

    try {
        val acceptAndContinueButton =
            device.findObject(By.res("com.android.chrome", "terms_accept"))
        acceptAndContinueButton?.click()

        Thread.sleep(2000)

        val noThanksButton = device.findObject(By.res("com.android.chrome", "negative_button"))
        noThanksButton?.click()
    } catch (e: UiObjectNotFoundException) {
        // nothing
    }

    return try {
        val username = device.findObject(UiSelector().resourceId("username_display"))
        username.text = USER_MAIL

        val password = device.findObject(UiSelector().resourceId("password"))
        password.text = PASSWORD

        val button = device.findObject(UiSelector().resourceId("kc-login"))
        button.click()

        Thread.sleep(5000) //
    } catch (e: UiObjectNotFoundException) {
        throw e
    }
}

/**
 * Should be called from some screen with the nav_bar.
 * Ends on the AccountActivity.
 */
fun logout() {
    clickOn(R.string.nav_bar_account)

    waitUntilActivityVisible<AccountActivity>()

    try {
        onView(withId(R.id.account_scroll_view)).perform(swipeUp())
        onView(withId(R.id.account_signout_textview)).perform(click())
        onView(withText("Confirmer")).perform(click())
        Thread.sleep(2000)
        waitUntilActivityVisible<AccountActivity>()
    } catch (e: NoMatchingViewException) {
    }
}

/**
 * Call it on the StoreLocatorActivity
 */
fun choosePdv(pdvName: String = DEFAULT_STORE) {
    // Not mandatory ?PermissionGranter.allowPermissionsIfNeeded(Manifest.permission.ACCESS_FINE_LOCATION)

    waitUntilActivityVisible<StoreLocatorActivity>(20, true)

    onView(withId(R.id.search_src_text)).perform(click()).perform(typeText(pdvName))

    Thread.sleep(2000)
    onView(withText("$pdvName, France")).inRoot(isPlatformPopup()).perform(click())

    Thread.sleep(10000)

    clickListItemChild(R.id.store_locator_recyclerview, 1, R.id.store_locator_store_cell_choose)

//        onView(withId(R.id.store_locator_recyclerview))
//                .check(matches(atPosition(1, hasDescendant(withId(R.id.store_locator_store_cell_choose)))))
//                .perform(RecyclerViewActions.actionOnItemAtPosition<StoreListAdapter.StoreViewHolder>(1, click()))

    waitUntilActivityVisible<StoreDetailActivity>()

    clickOn(R.id.store_cta_choose)
}

/**
 * call from any screen with cart in topbar.
 */
fun emptyCart() {
    if (!checkDisplayed(R.id.cart_summary_price, R.string.shopping_cart_summary_empty)) {
        clickOn(R.id.toolbar_shopping_cart_summary)

        waitUntilActivityVisible<ShoppingCartActivity>()

        clickMenu(R.id.empty_shop_cart)

        clickDialogPositiveButton()

        waitForViewDisplayed(R.id.empty_action)
        clickBack()
    }
}
