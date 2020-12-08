package com.intermarche.moninter.uitests

import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.AccountHelpActivity
import com.intermarche.moninter.ui.account.management.AccountInfoActivity
import com.intermarche.moninter.ui.account.management.address.AccountAddressesActivity
import com.intermarche.moninter.ui.account.management.address.AccountEditShippingAddressActivity
import com.intermarche.moninter.ui.account.management.discount.AccountDiscountsActivity
import com.intermarche.moninter.ui.account.management.preferences.NotificationsActivity
import com.intermarche.moninter.ui.account.management.profile.AccountProfileActivity
import com.intermarche.moninter.ui.account.ordersListMarketPlace.AccountOrdersListWithMarketPlaceActivity
import com.intermarche.moninter.uitests.utils.BaseTest
import com.intermarche.moninter.uitests.utils.waitForViewHidden
import com.intermarche.moninter.uitests.utils.waitUntilActivityVisible
import com.schibsted.spain.barista.assertion.BaristaVisibilityAssertions.assertDisplayed
import com.schibsted.spain.barista.assertion.BaristaVisibilityAssertions.assertNotDisplayed
import com.schibsted.spain.barista.interaction.BaristaClickInteractions.clickOn
import com.schibsted.spain.barista.interaction.BaristaEditTextInteractions.writeTo
import com.schibsted.spain.barista.interaction.BaristaListInteractions.clickListItem
import com.schibsted.spain.barista.interaction.BaristaSpinnerInteractions.clickSpinnerItem
import org.junit.Test
import java.util.*

class `11_AccountUpdate`: BaseTest() {
    init {
        startConnected = true
    }

    @Test
    fun changePhoneNumber() {
        goToAccountInfoActivity()

        clickOn(R.id.account_info_item_profile)
        waitUntilActivityVisible<AccountProfileActivity>()
        takeScreenshot("AccountProfileActivity")

        val uniqueCellPhone = "06${Date().time.toString().substring(0, 8)}"
        writeTo(R.id.account_profil_textinput_cell_phone, uniqueCellPhone)

        clickOn(R.id.account_profil_save)

        waitUntilActivityVisible<AccountInfoActivity>()

        // Check saved !
        clickOn(R.id.account_info_item_profile)
        waitUntilActivityVisible<AccountProfileActivity>()
        takeScreenshot("AccountProfileActivity")

        // --> this one not working ?
//        com.schibsted.spain.barista.internal.failurehandler.BaristaException: View (with id is <fr.stime.mcommerce.debug:id/account_profil_textinput_cell_phone>) didn't match condition ((is displayed on the screen to the user and with text: is "0616062952"))

        assertDisplayed(uniqueCellPhone)
    }


    @Test
    fun addAddress() {
        goToAccountInfoActivity()
        clickOn(R.id.account_info_item_addresses)
        waitUntilActivityVisible<AccountAddressesActivity>()
        takeScreenshot("AccountAddressesActivity")

        clickOn(R.string.account_addresses_delivery_addresses)
        waitUntilActivityVisible<AccountEditShippingAddressActivity>()
        takeScreenshot("AccountEditShippingAddressesActivity")

        writeTo(R.id.account_address_edit_label, "Maison")

        // TODO: hangup sometimes.
        clickSpinnerItem(R.id.account_address_edit_floor, 2)

        writeTo(R.id.account_address_edit_address, "45 rue Pierre et Marie Currie")
        writeTo(R.id.account_address_edit_zipcode, "02430")

        waitForViewHidden(R.id.account_address_edit_zipcode_progress)

        clickOn(R.string.account_address_edit_save)

        waitUntilActivityVisible<AccountAddressesActivity>()

        // Then delete the address !

        // Expect it is last item.
        clickListItem(R.id.account_addresses_addresses_list, 3)
        waitUntilActivityVisible<AccountEditShippingAddressActivity>()
        takeScreenshot("AccountEditShippingAddressesActivity")

        clickOn(R.string.account_address_edit_favorite)
        clickOn(R.string.delete_shipping_adress)
    }

    private fun goToAccountInfoActivity() {
        clickOn(R.string.nav_bar_account)
        waitUntilActivityVisible<AccountActivity>()
        takeScreenshot("AccountActivity")

        clickOn(R.id.account_item_info)
        waitUntilActivityVisible<AccountInfoActivity>()
        takeScreenshot("AccountInfoActivity")

    }
}
