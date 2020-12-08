package com.intermarche.moninter.uitests

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsActivity
import com.intermarche.moninter.ui.account.signup.SignUpTypeActivity
import com.intermarche.moninter.uitests.utils.BaseTest
import com.intermarche.moninter.uitests.utils.clickOn
import com.intermarche.moninter.uitests.utils.waitUntilActivityVisible
import com.schibsted.spain.barista.assertion.BaristaVisibilityAssertions.assertDisplayed
import com.schibsted.spain.barista.interaction.BaristaClickInteractions.clickOn
import com.schibsted.spain.barista.interaction.BaristaEditTextInteractions.writeTo
import com.schibsted.spain.barista.interaction.BaristaKeyboardInteractions.pressImeActionButton
import com.schibsted.spain.barista.interaction.BaristaPickerInteractions.setDateOnPicker
import com.schibsted.spain.barista.interaction.BaristaScrollInteractions.scrollTo
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class `01_AccountCreation` : BaseTest() {
    init {
        startConnected = false
    }

    @Test
    fun accountCreation() {
        clickOn(R.string.nav_bar_account)
        waitUntilActivityVisible<AccountActivity>()
        takeScreenshot("AccountActivity")

        clickOn(R.id.sign_up_button)

        waitUntilActivityVisible<SignUpCredentialsActivity>()
        takeScreenshot("SignupCredentialsActivity")

        clickOn(R.id.signup_email)

        writeTo(R.id.signup_email, "espresso${System.currentTimeMillis()}@yopmail.com")
        pressImeActionButton()

        writeTo(R.id.signup_password, "password")
        pressImeActionButton()

        waitUntilActivityVisible<SignUpTypeActivity>()
        takeScreenshot("SignupTypeActivity")

        //TODO: Doesn't work consistently yet.
        //clickSpinnerItem(R.id.full_form_gender_autocomplete, 1)

        writeTo(R.id.full_form_firstname, "Android")
        pressImeActionButton()

        writeTo(R.id.full_form_lastname, "Espresso")
        pressImeActionButton()

        clickOn(R.id.full_form_birthday)
        setDateOnPicker(1990, 1, 1)

        writeTo(R.id.address_auto_complete, "45 rue Pierre et Marie Currie")

        writeTo(R.id.full_form_postcode, "02430")
        writeTo(R.id.full_form_city, "Gauchy")

        writeTo(R.id.full_form_phone, "0612345678")

        scrollTo(R.id.full_form_optin_email_itm)
        clickOn("Non", 0)
        scrollTo(R.id.full_form_optin_sms_itm)
        clickOn("Non", 1)
        scrollTo(R.id.full_form_optin_email_partner)

        clickOn("Non", 2)
        scrollTo(R.id.full_form_optin_sms_partner)

        clickOn("Non", 3)
        takeScreenshot("FormCompleted")


        clickOn(R.id.full_form_next_button)
        assertDisplayed(R.string.signup_form_alert_title)
//        waitUntilActivityVisible<EmailActivationActivity>()

    }

}
