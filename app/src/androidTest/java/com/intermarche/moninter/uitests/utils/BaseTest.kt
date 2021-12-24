package com.intermarche.moninter.uitests.utils

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.matcher.ViewMatchers.assertThat
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.onboarding.OnboardingActivity
import com.intermarche.moninter.ui.welcome.WelcomeActivity
import com.schibsted.spain.barista.interaction.BaristaClickInteractions.clickOn
import org.hamcrest.CoreMatchers
import org.junit.Before
import org.junit.Rule
import org.junit.rules.Timeout
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
abstract class BaseTest {
    @get:Rule
    val timeout: Timeout = BackToHomeTimeout(120)

    @get:Rule
    val testName = TestFullName()

    private val APP_PACKAGE = "fr.stime.mcommerce.debug"
    private val LAUNCH_TIMEOUT = 5000L
    private lateinit var device: UiDevice

    private lateinit var screenshotter: Screenshotter

    /**
     * @property startConnected the state in which begin the test for the implementing test suite.
     * true: start connected, false : start disconnected, null : any.
     */
    protected var startConnected: Boolean? = null

    @Before
    fun startMainActivityFromHomeScreen() {
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        device.pressHome()

        // Wait for launcher
        val launcherPackage = getLauncherPackageName()
        assertThat(launcherPackage, CoreMatchers.notNullValue())
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT)

        // Launch the blueprint app
        val context = ApplicationProvider.getApplicationContext<Context>()
        val intent = context.packageManager.getLaunchIntentForPackage(APP_PACKAGE)
        intent?.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK) // Clear out any previous instances
        context.startActivity(intent)

        screenshotter = Screenshotter(testName, context)

        // Wait for the app to appear
        device.wait(Until.hasObject(By.pkg(APP_PACKAGE).depth(0)), LAUNCH_TIMEOUT)

        // Usual case: we are on HomeActivity
        val alreadyOnHome = waitUntilActivityVisible<HomeActivity>(5, false)

        // Not on home yet, onboarding should be in progress.
        if (!alreadyOnHome) {
            val onboardingWasShown = waitUntilActivityVisible<OnboardingActivity>(5, false)

            tryClick(R.id.button_agree) // Didomi

            // skip onboarding
            if (onboardingWasShown) {
                onView(withId(R.id.onboarding_skip_button)).perform(click())
            }

            val welcomeWasShown = waitUntilActivityVisible<WelcomeActivity>(5, false)

            if (welcomeWasShown) {
                clickOn(R.id.welcome_store_button)
                choosePdv()

                waitUntilActivityVisible<SignUpCredentialsActivity>()

                clickOn(R.id.signup_email_later_button)
                // Activity Home, not connected, pdv chosen
            }
        }

        tryClick(R.id.button_agree) // Didomi

        // If Welcome message is one of the default ones, then user is not connected.
        val isDisconnected = checkDisplayed(R.id.txtUserName, R.string.bonjour_home_screen) ||
            checkDisplayed(R.id.txtUserName, R.string.bonsoir_home_screen)

        if (startConnected != null) {
            when {
                startConnected == null ||
                    startConnected == !isDisconnected -> {
                } // skip, nothing to do.
                isDisconnected -> { // and startConnected is true
                    clickOn(R.string.nav_bar_account)
                    waitUntilActivityVisible<AccountActivity>()
                    login()
                    clickOn(R.string.nav_bar_store)
                    waitUntilActivityVisible<HomeActivity>()
                }

                !isDisconnected -> { // and startConnected is false
                    logout()
                    clickOn(R.string.nav_bar_store)
                    waitUntilActivityVisible<HomeActivity>()
                }
            }
        }

        emptyCart()
        // Activity Home, connected as startConnected choice, pdv chosen
        takeScreenshot("Start")
    }

    protected fun takeScreenshot(tag: String) {
        screenshotter.capture(tag)
    }
}
